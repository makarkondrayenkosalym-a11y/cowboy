#!/usr/bin/env python3
"""Launch the Forge dedicated server, wait for the 'Done' line, then stop it."""
from __future__ import annotations

import os
import queue
import signal
import subprocess
import sys
import threading
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUN_DIR = ROOT / "run"
LOG_PATH = ROOT / "build" / "server-smoke.log"
STARTUP_TIMEOUT = 180
SHUTDOWN_TIMEOUT = 25


def main() -> int:
    RUN_DIR.mkdir(parents=True, exist_ok=True)
    LOG_PATH.parent.mkdir(parents=True, exist_ok=True)
    (RUN_DIR / "eula.txt").write_text("eula=true\n", encoding="utf-8")

    command = ["gradle", "runServer", "--no-daemon"]
    process = subprocess.Popen(
        command,
        cwd=ROOT,
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        bufsize=1,
        start_new_session=True,
    )

    lines: queue.Queue[str | None] = queue.Queue()

    def read_output() -> None:
        assert process.stdout is not None
        for line in process.stdout:
            lines.put(line)
        lines.put(None)

    reader = threading.Thread(target=read_output, daemon=True)
    reader.start()

    started = False
    collected: list[str] = []
    deadline = time.monotonic() + STARTUP_TIMEOUT

    try:
        with LOG_PATH.open("w", encoding="utf-8") as log:
            while time.monotonic() < deadline:
                try:
                    line = lines.get(timeout=1.0)
                except queue.Empty:
                    if process.poll() is not None:
                        break
                    continue

                if line is None:
                    break

                collected.append(line)
                log.write(line)
                log.flush()
                print(line, end="")

                if "Done (" in line and "For help" in line:
                    started = True
                    break

        if not started:
            print(f"Dedicated server did not reach its ready state within {STARTUP_TIMEOUT}s.")
            return 1

        print("Dedicated server reached the ready state; requesting a clean stop.")
        if process.stdin is not None:
            try:
                process.stdin.write("stop\n")
                process.stdin.flush()
            except (BrokenPipeError, OSError):
                pass

        try:
            process.wait(timeout=SHUTDOWN_TIMEOUT)
        except subprocess.TimeoutExpired:
            # A successful startup is still a valid smoke test. Stop the remaining process tree.
            os.killpg(process.pid, signal.SIGTERM)
            try:
                process.wait(timeout=5)
            except subprocess.TimeoutExpired:
                os.killpg(process.pid, signal.SIGKILL)
                process.wait(timeout=5)

        return 0
    finally:
        if process.poll() is None:
            try:
                os.killpg(process.pid, signal.SIGTERM)
                process.wait(timeout=5)
            except Exception:
                pass


if __name__ == "__main__":
    raise SystemExit(main())
