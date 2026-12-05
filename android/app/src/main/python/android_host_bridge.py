"""Chaquopy adapter backed by the native Android services."""
from com.abbas.cocbot import AndroidHost
from com.abbas.cocbot import CaptureService
from java import jclass
import numpy as np

class AndroidHostBridge:
    def capture_rgb(self):
        data = AndroidHost.captureBytes()
        if data is None:
            raise RuntimeError("No screen frame available. Grant MediaProjection permission.")
        width = int(AndroidHost.frameWidth())
        height = int(AndroidHost.frameHeight())
        return np.frombuffer(data, dtype=np.uint8).reshape((height, width, 3)).copy()

    def tap(self, x, y, count=1, delay=0, pointer=0):
        if not AndroidHost.tap(float(x), float(y), int(count), float(delay)):
            raise RuntimeError("Accessibility tap failed or service is disabled.")

    def touch_down(self, x, y, pointer=0):
        raise NotImplementedError("Continuous multi-pointer touch is not implemented in this Android build.")

    def touch_up(self, pointer=0):
        raise NotImplementedError("Continuous multi-pointer touch is not implemented in this Android build.")

    def swipe(self, x1, y1, x2, y2, duration_ms=100, hold_end_ms=0, pointer=0):
        if not AndroidHost.swipe(float(x1), float(y1), float(x2), float(y2), int(duration_ms)):
            raise RuntimeError("Accessibility swipe failed.")

    def pinch(self, direction="out", percent=1.0):
        raise NotImplementedError("Pinch gesture is not implemented yet.")

    def launch_game(self):
        # Android package launch requires a Context; BotRunnerService exposes the game launcher.
        from com.abbas.cocbot import BotRunnerService
        raise NotImplementedError("Game launcher context bridge still needs wiring.")

    def stop_game(self):
        raise NotImplementedError("Stopping the game is intentionally not implemented.")

    def is_game_running(self):
        return False
