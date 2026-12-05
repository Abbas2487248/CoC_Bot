"""Entry point invoked by the native Android host after permissions are granted."""
def run_bot(instance_id="main"):
    from utils import init_instance, disable_sleep
    from log import enable_logging
    from coc_bot import CoC_Bot

    # Android host handles screen-capture and accessibility permissions.
    init_instance(instance_id)
    enable_logging(instance_id)
    CoC_Bot().run()
