# Stock Exchange Simulation

A multi-threaded Java application simulating a stock market with autonomous brokers performing buy/sell operations based
on different trading strategies.

## Features

- **Real-time Stock Market Simulation**: Dynamic market with fluctuating stock prices
- **Autonomous Broker Agents**: Multiple brokers with different trading styles
- **Market Events**: Random market events affecting stock volatility
- **Market Crash Detection**: Automatic market halt when index drops below threshold
- **Transaction History**: Complete audit trail of all broker operations
- **Configurable Parameters**: External configuration for market behavior

## Architecture

### Core Components

- **StockMarket**: Main market coordinator managing stocks, index calculation, and broker registration
- **Broker**: Autonomous trading agents with configurable trading styles (AGGRESSIVE/CONSERVATIVE)
- **Stock**: Individual stock entities with price history and volatility tracking
- **MarketEvent**: Random events that modify stock prices and volatility

### Trading Styles

- **AGGRESSIVE**: Trades any stock, higher risk/reward
- **CONSERVATIVE**: Only buys stable stocks, sells unstable ones first

## Configuration

Create `app.properties` in the classpath:

```properties
# Market Configuration
market.thread.pool.size=4
market.default.index=100.0
market.crash.threshold=15
market.event.delay.seconds=10
market.timeout.seconds=60
# Broker Configuration
broker.count=5
broker.initial.capital=10000.0
broker.transaction.delay.millis=1000
# Display Configuration
double.format.pattern=%.2f
currency.symbol=$
```

## Build & Run

### Prerequisites

- Java 17+
- Maven 3.8+

### Build

```bash
mvn clean install
```

### Run

```bash
mvn exec:java -Dexec.mainClass="ua.foxminded.stock_exchange.Main"
```

Or run the JAR:

```bash
java -jar target/stock-exchange-1.0-SNAPSHOT.jar
```

## Testing

Run all tests:

```bash
mvn test
```

## Example Output

```
[12:34:56] Market initialized with index: 100.00
[12:34:56] Broker-1 (AGGRESSIVE) started with $10,000.00
[12:34:56] Broker-2 (CONSERVATIVE) started with $10,000.00
[12:34:57] Broker-1 bought AAPL at $150.00 (capital: $9,850.00)
[12:34:58] Market event: Tech boom (+15% volatility)
[12:35:00] Broker-2 sold MSFT at $300.00 (capital: $10,300.00)
[12:35:15] Market crashed! Index dropped 20% below threshold
[12:35:15] Broker-1 completed 127 transactions (final: $12,500.00)
```

## Design Patterns

- **Thread Pool Executor**: Concurrent broker execution
- **Observer Pattern**: Market event propagation
- **Strategy Pattern**: Trading style implementations
- **Singleton**: Static random provider for testability

## Thread Safety

- **CopyOnWriteArrayList**: Thread-safe stock collections
- **AtomicBoolean**: Market running state
- **Synchronized**: Transaction registration and index updates
- **CountDownLatch**: Graceful shutdown coordination

## Concurrency Model

```
Main Thread
    ├─> ScheduledExecutorService (Market Events)
    │   └─> randomEventOccurs() every N seconds
    ├─> ScheduledExecutorService (Timeout)
    │   └─> closeMarket() after timeout
    └─> ExecutorService (Brokers)
        ├─> Broker-1 thread
        ├─> Broker-2 thread
        └─> ...
```

## Performance Analysis

For detailed performance analysis including thread activity monitoring and memory/GC analysis with jVisualVM,
see [PERFORMANCE_ANALYSIS.md](PERFORMANCE_ANALYSIS.md).
