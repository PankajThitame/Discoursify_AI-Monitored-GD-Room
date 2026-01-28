import { ICE } from "../webrtc/iceConfig";

export class PeerManager {
  constructor({ localStream, userId, sendSignal, onRemoteStream }) {
    this.userId = String(userId);
    this.sendSignal = sendSignal;
    this.onRemoteStream = onRemoteStream;

    this.peers = new Map();
    this.iceQueue = new Map();

    // Ensure localStream is available
    if (!localStream) {
      console.warn("⚠️ PeerManager created without localStream");
    }
    this.localStream = localStream;
  }

  // ---------------- PEER ----------------
  getOrCreatePeer(remoteUserId) {
    const remoteId = String(remoteUserId);
    
    if (this.peers.has(remoteId)) {
      return this.peers.get(remoteId);
    }

    console.log("🔗 Creating peer connection for", remoteId);
    const pc = new RTCPeerConnection(ICE);

    // Attach local tracks IMMEDIATELY when peer is created
    if (this.localStream) {
      this.localStream.getTracks().forEach((track) => {
        pc.addTrack(track, this.localStream);
      });
      console.log(`✅ Added ${this.localStream.getTracks().length} tracks to peer ${remoteId}`);
    } else {
      console.warn("⚠️ Local stream not ready for peer:", remoteId);
    }

    // ICE candidate handler
    pc.onicecandidate = (e) => {
      if (e.candidate) {
        // Only send ICE if remote description is set (or will be set soon)
        // The queue will handle candidates that arrive too early
        this.sendSignal("ICE", {
          userId: remoteId,
          candidate: e.candidate
        });
      } else {
        console.log(`✅ ICE gathering complete for ${remoteId}`);
      }
    };

    // Remote stream handler
    pc.ontrack = (e) => {
      if (e.streams && e.streams[0]) {
        console.log(`📹 Received remote stream from ${remoteId}`);
        this.onRemoteStream(remoteId, e.streams[0]);
      }
    };

    // Connection state monitoring
    pc.onconnectionstatechange = () => {
      console.log(`🔌 Peer ${remoteId} state: ${pc.connectionState}`);
      if (["disconnected", "failed", "closed"].includes(pc.connectionState)) {
        console.warn(`⚠️ Peer ${remoteId} disconnected, cleaning up`);
        this.removePeer(remoteId);
      }
    };

    // ICE connection state monitoring
    pc.oniceconnectionstatechange = () => {
      console.log(`🧊 Peer ${remoteId} ICE state: ${pc.iceConnectionState}`);
    };

    this.peers.set(remoteId, pc);
    this.iceQueue.set(remoteId, []);
    return pc;
  }

  // ---------------- OFFER ----------------
  async createOffer(remoteUserId) {
    const remoteId = String(remoteUserId);
    
    if (!this.localStream) {
      throw new Error("Cannot create offer: local stream not available");
    }

    try {
      const pc = this.getOrCreatePeer(remoteId);

      // Check if already have a connection in progress
      if (pc.signalingState !== "stable") {
        console.warn(`⚠️ Cannot create offer for ${remoteId}, signaling state: ${pc.signalingState}`);
        return;
      }

      console.log(`📤 Creating OFFER for ${remoteId}...`);
      const offer = await pc.createOffer({
        offerToReceiveAudio: true,
        offerToReceiveVideo: true
      });
      
      await pc.setLocalDescription(offer);
      console.log(`✅ OFFER created and set as local description for ${remoteId}`);

      this.sendSignal("OFFER", {
        userId: remoteId,
        sdp: pc.localDescription
      });

      // Flush any queued ICE candidates that arrived before offer was created
      this.flushIce(remoteId);
    } catch (error) {
      console.error(`❌ Failed to create offer for ${remoteId}:`, error);
      throw error;
    }
  }

  // ---------------- ANSWER ----------------
  async handleOffer({ userId, sdp }) {
    const remoteId = String(userId);
    
    if (!sdp) {
      console.warn(`⚠️ Invalid OFFER from ${remoteId}: missing SDP`);
      return;
    }

    if (!this.localStream) {
      throw new Error("Cannot handle offer: local stream not available");
    }

    try {
      const pc = this.getOrCreatePeer(remoteId);

      // Glare protection: if we're already in a signaling state, ignore
      if (pc.signalingState !== "stable" && pc.signalingState !== "have-local-offer") {
        console.warn(`⚠️ Ignoring OFFER from ${remoteId}, signaling state: ${pc.signalingState}`);
        return;
      }

      // If we already have a local offer (we initiated), this is a glare situation
      // The deterministic userId comparison should prevent this, but handle it defensively
      if (pc.signalingState === "have-local-offer") {
        console.warn(`⚠️ OFFER glare detected from ${remoteId}, ignoring`);
        return;
      }

      console.log(`📥 Handling OFFER from ${remoteId}...`);
      await pc.setRemoteDescription(new RTCSessionDescription(sdp));
      console.log(`✅ Remote description set for ${remoteId}`);

      const answer = await pc.createAnswer({
        offerToReceiveAudio: true,
        offerToReceiveVideo: true
      });
      await pc.setLocalDescription(answer);
      console.log(`✅ ANSWER created and set as local description for ${remoteId}`);

      this.sendSignal("ANSWER", {
        userId: remoteId,
        sdp: pc.localDescription
      });

      // Flush queued ICE candidates now that remote description is set
      this.flushIce(remoteId);
    } catch (error) {
      console.error(`❌ Failed to handle offer from ${remoteId}:`, error);
      throw error;
    }
  }

  async handleAnswer({ userId, sdp }) {
    const remoteId = String(userId);
    
    if (!sdp) {
      console.warn(`⚠️ Invalid ANSWER from ${remoteId}: missing SDP`);
      return;
    }

    const pc = this.peers.get(remoteId);
    if (!pc) {
      console.warn(`⚠️ Received ANSWER from unknown peer: ${remoteId}`);
      return;
    }

    // Validate signaling state
    if (pc.signalingState !== "have-local-offer") {
      console.warn(`⚠️ Ignoring ANSWER from ${remoteId}, signaling state: ${pc.signalingState}`);
      return;
    }

    try {
      console.log(`📥 Handling ANSWER from ${remoteId}...`);
      await pc.setRemoteDescription(new RTCSessionDescription(sdp));
      console.log(`✅ Remote description set for ${remoteId}`);

      // Flush queued ICE candidates now that remote description is set
      this.flushIce(remoteId);
    } catch (error) {
      console.error(`❌ Failed to handle answer from ${remoteId}:`, error);
      throw error;
    }
  }

  // ---------------- ICE ----------------
  async handleIce({ userId, candidate }) {
    const remoteId = String(userId);
    
    if (!candidate) {
      console.warn(`⚠️ Invalid ICE from ${remoteId}: missing candidate`);
      return;
    }

    const pc = this.peers.get(remoteId);
    if (!pc) {
      console.warn(`⚠️ Received ICE from unknown peer: ${remoteId}, queuing`);
      // Queue for later if peer doesn't exist yet
      const queue = this.iceQueue.get(remoteId) || [];
      queue.push(candidate);
      this.iceQueue.set(remoteId, queue);
      return;
    }

    // If remote description is not set yet, queue the candidate
    if (!pc.remoteDescription) {
      console.log(`⏳ Queuing ICE candidate for ${remoteId} (remote description not set)`);
      const queue = this.iceQueue.get(remoteId) || [];
      queue.push(candidate);
      this.iceQueue.set(remoteId, queue);
      return;
    }

    // Remote description is set, add candidate immediately
    try {
      await pc.addIceCandidate(new RTCIceCandidate(candidate));
    } catch (error) {
      // Ignore duplicate or invalid candidates
      if (error.name !== "OperationError" && error.name !== "InvalidStateError") {
        console.warn(`⚠️ Failed to add ICE candidate for ${remoteId}:`, error);
      }
    }
  }

  async flushIce(remoteUserId) {
    const remoteId = String(remoteUserId);
    const pc = this.peers.get(remoteId);
    
    if (!pc) {
      console.warn(`⚠️ Cannot flush ICE: peer ${remoteId} not found`);
      return;
    }

    if (!pc.remoteDescription) {
      console.warn(`⚠️ Cannot flush ICE: remote description not set for ${remoteId}`);
      return;
    }

    const queue = this.iceQueue.get(remoteId) || [];
    if (queue.length === 0) return;

    console.log(`🔄 Flushing ${queue.length} queued ICE candidates for ${remoteId}`);
    
    while (queue.length > 0) {
      const candidate = queue.shift();
      try {
        await pc.addIceCandidate(new RTCIceCandidate(candidate));
      } catch (error) {
        // Ignore duplicate or invalid candidates
        if (error.name !== "OperationError" && error.name !== "InvalidStateError") {
          console.warn(`⚠️ Failed to flush ICE candidate for ${remoteId}:`, error);
        }
      }
    }
    
    this.iceQueue.set(remoteId, []);
  }

  // ---------------- CLEANUP ----------------
  removePeer(remoteUserId) {
    const remoteId = String(remoteUserId);
    const pc = this.peers.get(remoteId);
    
    if (!pc) return;

    console.log(`🗑️ Removing peer ${remoteId}`);
    pc.close();
    this.peers.delete(remoteId);
    this.iceQueue.delete(remoteId);
  }

  close() {
    console.log("🧹 Closing all peer connections");
    this.peers.forEach((pc, remoteId) => {
      console.log(`Closing peer ${remoteId}`);
      pc.close();
    });
    this.peers.clear();
    this.iceQueue.clear();
  }
}
