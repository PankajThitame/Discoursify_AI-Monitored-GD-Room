import React, { useEffect, useRef, useState } from "react";

const DeviceCheck = ({ onJoin }) => {
  const videoRef = useRef(null);
  const audioCtxRef = useRef(null);
  const analyserRef = useRef(null);

  const [cameras, setCameras] = useState([]);
  const [mics, setMics] = useState([]);
  const [speakers, setSpeakers] = useState([]);

  const [cameraId, setCameraId] = useState("");
  const [micId, setMicId] = useState("");
  const [speakerId, setSpeakerId] = useState("");

  const [stream, setStream] = useState(null);
  const [micLevel, setMicLevel] = useState(0);

  useEffect(() => {
    async function initDevices() {
      try {
        const tempStream = await navigator.mediaDevices.getUserMedia({
          video: true,
          audio: true
        });

        const devices = await navigator.mediaDevices.enumerateDevices();

        setCameras(devices.filter(d => d.kind === "videoinput"));
        setMics(devices.filter(d => d.kind === "audioinput"));
        setSpeakers(devices.filter(d => d.kind === "audiooutput"));

        setCameraId(devices.find(d => d.kind === "videoinput")?.deviceId || "");
        setMicId(devices.find(d => d.kind === "audioinput")?.deviceId || "");
        setSpeakerId(devices.find(d => d.kind === "audiooutput")?.deviceId || "");

        setStream(tempStream);
        if (videoRef.current) {
          videoRef.current.srcObject = tempStream;
        }

        setupMicMeter(tempStream);
      } catch (err) {
        alert("Camera/Microphone permission denied");
        console.error(err);
      }
    }

    initDevices();
  }, []);

  const setupMicMeter = (mediaStream) => {
    if (!audioCtxRef.current) {
      audioCtxRef.current = new (window.AudioContext ||
        window.webkitAudioContext)();
    }

    const audioCtx = audioCtxRef.current;

    const source = audioCtx.createMediaStreamSource(mediaStream);
    const analyser = audioCtx.createAnalyser();
    analyser.fftSize = 256;

    source.connect(analyser);

    analyserRef.current = analyser;

    const data = new Uint8Array(analyser.frequencyBinCount);

    const tick = () => {
      if (!analyserRef.current) return;
      analyserRef.current.getByteFrequencyData(data);

      const avg =
        data.reduce((sum, v) => sum + v, 0) / data.length / 255;

      setMicLevel(avg);
      requestAnimationFrame(tick);
    };

    tick();
  };

  const resumeAudioContext = async () => {
    if (audioCtxRef.current?.state === "suspended") {
      await audioCtxRef.current.resume();
    }
  };

  const changeDevices = async (newCam, newMic) => {
    await resumeAudioContext();

    stream?.getTracks().forEach(t => t.stop());

    const newStream = await navigator.mediaDevices.getUserMedia({
      video: newCam ? { deviceId: { exact: newCam } } : true,
      audio: newMic ? { deviceId: { exact: newMic } } : true
    });

    setStream(newStream);
    if (videoRef.current) {
      videoRef.current.srcObject = newStream;
    }

    setupMicMeter(newStream);
  };

  const testSpeaker = async () => {
    await resumeAudioContext();

    const audioCtx = audioCtxRef.current;
    if (!audioCtx) return;

    // Generate a beep tone instead of MP3 file
    const oscillator = audioCtx.createOscillator();
    const gainNode = audioCtx.createGain();

    oscillator.type = "sine";
    oscillator.frequency.value = 440; // A4 beep
    gainNode.gain.value = 0.2;

    oscillator.connect(gainNode);
    gainNode.connect(audioCtx.destination);

    oscillator.start();
    setTimeout(() => oscillator.stop(), 500);
  };

  const handleJoin = async () => {
    await resumeAudioContext();
    stream?.getTracks().forEach(t => t.stop());
    onJoin({ cameraId, micId, speakerId });
  };

  return (
    <div className="container py-4">
      <h4 className="mb-3">Device Check</h4>

      <div className="row">
        <div className="col-md-6">
          <video
            ref={videoRef}
            autoPlay
            muted
            playsInline
            className="w-100 rounded border"
          />
        </div>

        <div className="col-md-6">
          <div className="mb-3">
            <label>Camera</label>
            <select
              className="form-select"
              value={cameraId}
              onChange={async (e) => {
                setCameraId(e.target.value);
                await changeDevices(e.target.value, micId);
              }}
            >
              {cameras.map(c => (
                <option key={c.deviceId} value={c.deviceId}>
                  {c.label || "Camera"}
                </option>
              ))}
            </select>
          </div>

          <div className="mb-3">
            <label>Microphone</label>
            <select
              className="form-select"
              value={micId}
              onChange={async (e) => {
                setMicId(e.target.value);
                await changeDevices(cameraId, e.target.value);
              }}
            >
              {mics.map(m => (
                <option key={m.deviceId} value={m.deviceId}>
                  {m.label || "Microphone"}
                </option>
              ))}
            </select>

            <div className="progress mt-1">
              <div
                className="progress-bar"
                style={{ width: `${micLevel * 100}%` }}
              />
            </div>
          </div>

          <div className="mb-3">
            <label>Speaker</label>
            <select
              className="form-select"
              value={speakerId}
              onChange={(e) => setSpeakerId(e.target.value)}
            >
              {speakers.map(s => (
                <option key={s.deviceId} value={s.deviceId}>
                  {s.label || "Speaker"}
                </option>
              ))}
            </select>

            <button
              className="btn btn-sm btn-secondary mt-2"
              onClick={testSpeaker}
            >
              Test Speaker
            </button>
          </div>

          <button className="btn btn-primary w-100" onClick={handleJoin}>
            Join Meeting
          </button>
        </div>
      </div>
    </div>
  );
};

export default DeviceCheck;
