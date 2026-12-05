"""Chaquopy adapter backed by the native Android services."""
from com.abbas.cocbot import AndroidHost
import numpy as np

class AndroidHostBridge:
    def capture_rgb(self):
        data = AndroidHost.captureBytes()
        if data is None:
            raise RuntimeError("No screen frame available. Grant MediaProjection permission.")
        width, height = int(AndroidHost.frameWidth()), int(AndroidHost.frameHeight())
        return np.frombuffer(data, dtype=np.uint8).reshape((height, width, 3)).copy()

    def tap(self, x, y, count=1, delay=0, pointer=0):
        if not AndroidHost.tap(float(x), float(y), int(count), float(delay)):
            raise RuntimeError("Accessibility tap failed or service is disabled.")

    def touch_down(self, x, y, pointer=0):
        raise NotImplementedError("The original deployment routine requires simultaneous held pointers; Android Accessibility gesture continuation is not implemented yet.")

    def touch_up(self, pointer=0):
        raise NotImplementedError("The original deployment routine requires simultaneous held pointers; Android Accessibility gesture continuation is not implemented yet.")

    def swipe(self, x1, y1, x2, y2, duration_ms=100, hold_end_ms=0, pointer=0):
        if not AndroidHost.swipe(float(x1), float(y1), float(x2), float(y2), int(max(80, duration_ms))):
            raise RuntimeError("Accessibility swipe failed.")

    def pinch(self, direction="out", percent=1.0):
        if not AndroidHost.pinch(str(direction), float(percent)):
            raise RuntimeError("Accessibility pinch failed.")

    def launch_game(self):
        if not AndroidHost.launchGame():
            raise RuntimeError("Clash of Clans is not installed or could not be launched.")

    def stop_game(self):
        AndroidHost.stopGame()

    def is_game_running(self):
        return bool(AndroidHost.isGameForeground())
