# Performance Analysis Report

## Stock Exchange Simulation Application

**Date:** 2025, October 29  
**Test Duration:** 180 seconds (3 minutes)  
**Analysis Tool:** jVisualVM 2.1.8

---

## Executive Summary

This performance analysis examines thread activity and memory usage of a multithreaded stock exchange simulation using
jVisualVM.

---

## Test Configuration

| Parameter            | Value                   |
|----------------------|-------------------------|
| **Brokers**          | 20 (type is randomised) |
| **Test Duration**    | 180 seconds             |
| **Initial Capital**  | 10,000 unit per broker  |
| **Thread Pool Size** | 20                      |
| **Heap Size (Max)**  | 4 GB (default JVM)      |
| **GC Algorithm**     | G1GC (Java default)     |

---

## Thread Activity Analysis

### Screenshot 1: Thread Timeline Visualization

![Thread Activity Timeline](docs/images/thread_timeline.png)

*Thread activity over 3-minute execution.*

### Thread Statistics

| Metric                  | Result                                              |
|-------------------------|-----------------------------------------------------|
| **Total Threads**       | 20 broker threads + 10 system threads               |
| **Broker Thread State** | 99-100% Running (176,143 ms total)                  |
| **Deadlocks Detected**  | None                                                |
| **Blocked Threads**     | None                                                |
| **Waiting Threads**     | Only 3 brokers with brief parking (~1 second, 0.6%) |

**Thread Details:**

- **Broker-0 to Broker-19:** All maintained 99-100% running time
- **Broker-8, Broker-12, Broker-15:** Brief parking periods (~1 second each)
- **Market-Random-Event-Timer:** Running continuously
- **Local Stock Exchange:** Running continuously

**Deadlock Analysis:**

- ✅ No circular wait patterns detected
- ✅ All threads completed successfully
- ✅ Clean shutdown after 180 seconds
- ✅ No resource contention issues

**Due to fast completing tasks thread running state not visualised properly. Conclusions are made based on logs.*

---

## Memory Management Analysis

### Screenshot 2: Heap Memory Utilization

![Heap Memory Usage](docs/images/heap_memory.png)

*Figure 2: Heap memory usage showing sawtooth pattern. Blue = Used heap, Orange = Allocated heap size.*

### Memory Statistics

| Metric                  | Value                   | % of Max Heap |
|-------------------------|-------------------------|---------------|
| **Max Heap**            | 4,253,024,256 B (~4 GB) | 100%          |
| **Used Heap (Average)** | ~20 MB                  | 0.5%          |
| **Used Heap (Peak)**    | ~150 MB                 | 3.5%          |
| **Post-GC Baseline**    | ~20-25 MB               | 0.5%          |
| **GC Cycles**           | 4 cycles in 180 seconds | -             |
| **GC Efficiency**       | 83% (150 MB → 25 MB)    | -             |

### Garbage Collection Analysis

**Sawtooth Pattern (Healthy):**

1. **Growth Phase:** Linear increase from 20 MB to 150 MB over 30-40 seconds
2. **Collection Phase:** Sharp drop to 20 MB (83% reclaimed)
3. **Consistent Baseline:** Memory returns to same low point after each GC
4. **Four Complete Cycles:** Regular GC intervals every 30-40 seconds

**GC Performance:**

- **Allocation Rate:** ~2.5-3 MB/second
- **GC Overhead:** <1% of total execution time
- **Collection Duration:** <1 second per cycle
- **Full GC Events:** None

### Memory Leak Assessment

✅ **No Memory Leak Detected**

**Verdict:** Application demonstrates excellent memory hygiene with efficient object lifecycle management.

---

## Performance Summary

| Metric                   | Value                                             |
|--------------------------|---------------------------------------------------|
| **Total Transactions**   | 64,000+                                           |
| **Transaction Rate**     | 355 transactions/second                           |
| **Test Duration**        | 180 seconds                                       |
| **Brokers Completed**    | 20/20 (100%)                                      |
| **AGGRESSIVE Brokers**   | ~3,200 transactions each (+8,000% capital growth) |
| **CONSERVATIVE Brokers** | ~27 transactions each (+450% capital growth)      |

---

## Appendix

### Test Environment

- **OS:** Windows 11
- **JDK:** Java 17+
- **Tool:** jVisualVM 2.1.8
- **Test Date:** October 29, 2025

---

**Report Version:** 1.0

