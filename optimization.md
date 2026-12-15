# The Aether: optimization report

[README](README.md) · [Benchmark contribution guide](CONTRIBUTING.md)

## Recorded results

“Original” means the compatible native baseline before the measured optimization.
It does not compare a running Minecraft 1.21.1 instance with Minecraft 26.1.2.
The numbers describe only the operation named in each row.

| Measured operation | Unit | Original median | Optimized median | Samples per variant |
|---|---|---:|---:|---:|
| Empty query CPU | nanoseconds / query | 579.511 | 48.0184 | 16 |
| Empty query allocation | bytes / query | 472 | 0 | 16 |
| Early hit CPU | nanoseconds / query | 612.55 | 52.4044 | 16 |
| Early hit allocation | bytes / query | 584 | 112 | 16 |
| Late hit CPU | nanoseconds / query | 617.217 | 84.4515 | 16 |
| Late hit allocation | bytes / query | 584 | 112 | 16 |

![Original versus optimized measurements](benchmarks/results/original-vs-optimized.svg)

[Raw measured CSV](benchmarks/results/accessories.csv) · [Normalized plotting data](benchmarks/results/comparison.csv) · [Machine-readable summary](benchmarks/results/summary.json)

## What changed

The internal accessory bridge exposes eighteen aliases for six distinct
containers containing eight logical slots. Both first-match and all-match queries
previously rebuilt a LinkedHashSet from those aliases on every call. Equipment
queries occur repeatedly while rendering and applying accessory behavior.

The holder now constructs an ordered immutable list of its six distinct
containers once. Its public alias map is exposed as a read-only structural view,
so this fixed layout cannot become inconsistent with the cached list. Actual
container contents remain mutable through the existing equip/unequip API. Queries
continue reading current ItemStacks: results and equipped-item lists are not
cached. Alias order, first-match order, and the eight-slot layout are preserved.

The same ordered view also avoids redundant alias iteration during equip/reset.
The cached list belongs to the entity-owned holder; there is no new global entity
map or cross-world cache. The earlier native attachment lifetime fix remains in
place. Successful first-match queries still create their required result and slot
reference objects; this change removes the repeated container-set overhead.

## Correctness and thread ownership

The fixture compares the original query with production for empty misses, early
hits, and late hits. Slot names, indices, and ItemStack components must agree. It
also checks that the alias map cannot be structurally mutated. This read-only
layout is an internal bridge contract; extensions must update slot contents
through containers rather than editing the alias map.

The benchmark and all entity inventory changes run on the isolated server thread.
No entity/world access was parallelized. This avoids data races and preserves
Minecraft's ownership rules while reducing unnecessary work.

## Measurement protocol

Run `./gradlew -PportNativeChecks -PportBenchmarks runNativeCheckServer` after
`python3 tools/bootstrap.py`. Only the separate fixture world is used. The real
native holder and a fixture player are constructed after game registries load.
The baseline query is retained in OriginalAccessoryQuery from commit `7c071be`.
Its original LinkedHashMap alias layout is prepared outside timing and references
the same live containers. The optimized read-only wrapper is not fed to the
baseline: doing so would add wrapper-iteration overhead absent from the original.
The [earlier wrapper-based samples](benchmarks/results/superseded-accessories-readonly-wrapper.csv)
are preserved for transparency and excluded from the current plots.

Each of the three workloads has eight warmup rounds and sixteen paired,
alternating measured samples per variant, with 200,000 queries per sample. A
volatile result sink prevents dead-code elimination. CPU time and allocated bytes
come from the measuring thread, not total JVM or system memory. The cached layout
is built before measurement; its small retained setup cost is not a per-query
allocation. This experiment does not measure whole-server TPS, total RAM, or
network latency.

## Recreate the plot

Install the plotting requirements in a separate Python environment, then run:

```sh
python3 -m pip install -r benchmarks/requirements.txt
python3 benchmarks/plot.py
```

The plotting script reads only committed comparison.csv. It does not inspect local
logs, authentication, launcher configuration, user directories, or network data.
Bars represent medians, dots show individual retained samples, and whiskers show
the interquartile range when enough samples are present. A single aggregate is
shown as a scalar with no invented uncertainty. SVG and PNG outputs are retained.

## Privacy and interpretation

Committed data retains sample numbers, units, game/toolchain versions, source
revisions, and integrity hashes. Names, player IDs, IP/MAC addresses, hostnames,
absolute workspace paths, tokens, and credentials are omitted. Original creator
attribution and license notices remain intact in the source repository.

Allocation is newly allocated bytes on the measuring thread; it is not retained
heap, RSS, or GPU memory. CPU time is not player-visible network latency. A cache
can reduce allocation while retaining memory, and multithreading can add overhead.
Neither a successful build nor a shorter startup log is a performance benchmark.
Full-modpack TPS, FPS, memory, and multiplayer behavior need their own matched
workloads before those broader improvements can be claimed.

## Optimized artifact validation

The optimized production JAR passed isolated packaged server and client checks.
The fixtures assert the production CodeSource so an IDE/source-class run cannot
be mistaken for a packaged-artifact result. See [scrubbed validation metadata](benchmarks/validation.json)
for artifact/source/dependency integrity evidence. No production server was changed.

To test the actual built JAR with the included fixture setup:

```sh
./gradlew -PportNativeChecks -I tools/packaged-checks.init.gradle -PaetherJar=build/libs/aether-port-26.1.2-1.5.8-port.3.jar runNativeCheckServer runNativeCheckClient
```

The client needs a graphics context; a virtual display/software OpenGL is suitable
for these smoke checks. These integration checks do not measure graphics-driver
performance or total server memory.

## Combined-pack namespace compatibility

The third port build relocates the remaining TriState compatibility helper into
`com.aetherteam.aether.compat.util`. Its enum values and behavior are unchanged.
The previous foreign Fabric package conflicted at module-layer resolution with
the native Fabric API base required by oωo. The source now keeps this helper and
all its consumers in the mod-owned namespace. CI audits the produced classes to
prevent this split-package failure from returning. The measured accessory-query
implementation is unchanged by this packaging fix.
