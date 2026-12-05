"""Android device bridge contract for the original CoC Bot.

The original bot algorithms consume normalized RGB frames and normalized
screen coordinates. The Android application will provide an implementation
backed by MediaProjection and an explicitly enabled AccessibilityService.

This module deliberately contains no fake device implementation: attempting
to use an unregistered bridge fails loudly instead of pretending that input
or capture succeeded.
"""
from __future__ import annotations

from typing import Protocol, runtime_checkable
import threading

@runtime_checkable
class AndroidDeviceBridge(Protocol):
    """Operations required from the Android host application."""

    def capture_rgb(self) -> object:
        """Return a screenshot as an HxWx3 RGB array compatible with NumPy."""
        ...

    def tap(self, x: float, y: float, count: int = 1, delay: float = 0,
            pointer: int = 0) -> None:
        """Tap normalized coordinates in the range 0..1."""
        ...

    def touch_down(self, x: float, y: float, pointer: int = 0) -> None:
        ...

    def touch_up(self, pointer: int = 0) -> None:
        ...

    def swipe(self, x1: float, y1: float, x2: float, y2: float,
              duration_ms: int = 100, hold_end_ms: int = 0,
              pointer: int = 0) -> None:
        """Perform a normalized-coordinate gesture."""
        ...

    def pinch(self, direction: str = "out", percent: float = 1.0) -> None:
        """Perform a two-pointer pinch gesture."""
        ...

    def launch_game(self) -> None:
        """Launch the installed game package using Android app APIs."""
        ...

    def stop_game(self) -> None:
        """Stop the game only when the host has an approved mechanism."""
        ...

    def is_game_running(self) -> bool:
        """Return whether the game package is currently in the foreground."""
        ...

_lock = threading.RLock()
_bridge: AndroidDeviceBridge | None = None

def register_bridge(bridge: AndroidDeviceBridge) -> None:
    """Register the bridge supplied by the Android host."""
    if not isinstance(bridge, AndroidDeviceBridge):
        raise TypeError("bridge does not implement AndroidDeviceBridge")
    global _bridge
    with _lock:
        _bridge = bridge

def get_bridge() -> AndroidDeviceBridge:
    """Return the registered Android bridge or raise a clear setup error."""
    with _lock:
        if _bridge is None:
            raise RuntimeError(
                "Android device bridge is not registered. "
                "Start the Android host services and register the bridge first."
            )
        return _bridge

def clear_bridge() -> None:
    """Clear the bridge, primarily for app shutdown and tests."""
    global _bridge
    with _lock:
        _bridge = None
