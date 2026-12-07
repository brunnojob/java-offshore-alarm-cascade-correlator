# Alarm Cascade Correlator | Offshore first-out triage

![A bus undervoltage cascades through the drive, lift pump and heat exchanger. A later sensor quality failure forms a separate group.](assets/demo.gif)

[![Build](https://github.com/brunnojob/java-offshore-alarm-cascade-correlator/actions/workflows/release.yml/badge.svg?branch=main)](https://github.com/brunnojob/java-offshore-alarm-cascade-correlator/actions/workflows/release.yml) [![Release](https://img.shields.io/github/v/release/brunnojob/java-offshore-alarm-cascade-correlator)](https://github.com/brunnojob/java-offshore-alarm-cascade-correlator/releases/latest) [![License](https://img.shields.io/github/license/brunnojob/java-offshore-alarm-cascade-correlator)](LICENSE) [![Language](https://img.shields.io/github/languages/top/brunnojob/java-offshore-alarm-cascade-correlator?label=language)](https://github.com/brunnojob/java-offshore-alarm-cascade-correlator)

Group offshore alarm cascades by equipment relationships and event time for faster first-out and sequence-of-events triage. [Open the project site](https://brunnojob.github.io/java-offshore-alarm-cascade-correlator/)

## Quick Start (Zero Install — 1 Command)

**Linux / macOS (x64 or arm64)**

```sh
curl -fsSL https://raw.githubusercontent.com/brunnojob/java-offshore-alarm-cascade-correlator/main/run.sh | sh
```

**Windows (x64 PowerShell)**

```powershell
irm https://raw.githubusercontent.com/brunnojob/java-offshore-alarm-cascade-correlator/main/run.ps1 | iex
```

Each launcher downloads the platform archive and its SHA-256 checksum, executes in a temporary directory and removes the directory on exit. Releases bundle the executable JAR and a minimized Java 21 runtime.

## Offshore and E&I use cases

- Triage the alarms that follow an MCC or VFD disturbance.
- Separate an independent instrument-quality alarm from a process alarm cascade.

The replay uses synthetic records and illustrative thresholds for training and diagnostics.

## CLI reference

| Argument | Behavior |
| --- | --- |
| --demo | Replay the built-in offshore scenario with timed, color-coded terminal output. |
| --demo --fast | Run the same scenario without replay delays. |
| --help | Print command usage. |
| No flags | Read commands or records from stdin. The download launcher defaults to demo mode. |
| --self-test | Run the existing engineering self-tests. |

Run the JAR with no flags to read headerless time,tag,parent CSV from stdin. Use seconds and enter a hyphen for a missing parent. Java 21 is only required when building from source.

On Linux or macOS, replay your own input through the published binary in one command.

```sh
sh -c "$(curl -fsSL https://raw.githubusercontent.com/brunnojob/java-offshore-alarm-cascade-correlator/main/run.sh)" -- --stdin < input.txt
```

## Architecture

The Java CLI validates chronological CSV records and forms clusters from parent tags inside a five-second window measured from the first event. The same correlator runs against stdin records and the replay. Results describe candidate initiating events.

## Build from source

```sh
javac Main.java
java Main --self-test
java Main < examples/input.txt
```

## Project notes

[View execution evidence](https://brunnojob.github.io/devstart-lab/proofs/java-offshore-alarm-cascade-correlator/)

Group alarm cascades by equipment dependencies and time windows to expose likely initiating events.

```sh
javac Main.java
java Main --self-test
java Main < examples/input.txt
```

Offline analysis of supplied records. Results depend on the installation data and configured engineering assumptions.

MIT. Built by [brunnodev](https://brunnodev.store).

## Execution proof

[![Executable proof](https://github.com/brunnojob/java-offshore-alarm-cascade-correlator/actions/workflows/proof.yml/badge.svg)](https://github.com/brunnojob/java-offshore-alarm-cascade-correlator/actions/workflows/proof.yml)

![Recorded program execution](docs/proof/execution.svg)

[Verified run](https://github.com/brunnojob/java-offshore-alarm-cascade-correlator/actions/runs/38018045160) · [Execution report](docs/proof/evidence.json)

Run `python .proof/record.py` after installing the prerequisites above. The scenarios execute repository code and verify exit codes and expected output. CI publishes `execution-proof` with the transcript, input fingerprints and source commit. The downloadable report identifies the exact tested version; the workflow badge tracks the latest run.

## Co-authorship

Contribution trailer:

```text
Co-authored-by: nyctophile <33561761+ineedfoundmyway@users.noreply.github.com>
```
