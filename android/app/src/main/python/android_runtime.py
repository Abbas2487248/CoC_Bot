"""Android runtime entry point for the original CoC Bot code."""
import time
import traceback
from pathlib import Path

def run():
    # Android bridge module uses the Java/Kotlin host services.
    from android_bridge import register_bridge
    from android_host_bridge import AndroidHostBridge
    register_bridge(AndroidHostBridge())
    from utils import init_instance
    from coc_bot import CoC_Bot
    init_instance("main")
    CoC_Bot().run()
