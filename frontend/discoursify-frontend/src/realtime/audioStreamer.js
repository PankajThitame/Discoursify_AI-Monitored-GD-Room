export function startAudioStream(mediaStream, socket) {
  const recorder = new MediaRecorder(mediaStream);

  recorder.ondataavailable = (e) => {
    if (e.data.size > 0) {
      socket.send("AUDIO", {
        data: e.data
      });
    }
  };

  recorder.start(2000);
  return recorder;
}
