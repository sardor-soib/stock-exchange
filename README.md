# Stock Exchange Simulation Application

A multi-threaded stock exchange simulation system that models stock trading with multiple brokers, market events, and
real-time price fluctuations.

## Features

- **Multi-threaded Trading**: Concurrent broker agents trading stocks simultaneously
- **Real-time Market Events**: Random events affecting stock prices globally
- **Market Index Tracking**: Monitors overall market health and crash conditions
- **Configurable Parameters**: External configuration via properties file
- **Comprehensive Logging**: SLF4J/Logback for detailed operation tracking

## Architecture

### Components

1. **StockMarket**: Central market managing all trading operations and index calculations
2. **Broker**: Trading agents that buy/sell stocks autonomously
3. **Stock**: Individual stock entities with dynamic pricing
4. **AppConfig**: Configuration management from properties file
5. **Events**: Market events that affect all stock prices

### Package Structure

```
ua.foxminded.stock_exchange/
├── StockExchangeApplication.java    # Main entry point
├── config/
│   └── AppConfig.java               # Configuration loader
├── Broker.java                      # Trading agent
├── Stock.java                       # Stock entity
├── StockMarket.java                 # Market operations
├── Stocks.java                      # Stock catalog (enum)
├── Events.java                      # Market events (enum)
├── ExchangeAction.java              # BUY/SELL actions
├── ExchangeTransaction.java         # Transaction record
├── DoubleUtil.java                  # Utility for formatting
└── RandomProvider.java              # Centralized random generation
```

## How It Works

1. **Initialization**: Application creates a stock market with 30 different stocks, each with multiple shares
2. **Broker Creation**: 20 brokers are initialized with starting capital
3. **Trading Cycle**:
    - Brokers randomly decide to BUY or SELL stocks
    - Each transaction updates stock prices
    - Market index is recalculated after each transaction
4. **Market Events**: Every second, random market events affect all stock prices globally
5. **Market Crash**: When the market index drops below threshold (10% by default), trading stops

## Configuration

Edit `src/main/resources/config.properties` to customize:

```properties
# Broker Settings
broker.count=20                          # Number of trading brokers
broker.initial.capital=10000.00          # Starting capital per broker
broker.transaction.sleep.min=100         # Min delay between trades (ms)
broker.transaction.sleep.max=1000        # Max delay between trades (ms)
# Market Settings
market.name=Local Stock Exchange         # Market name
market.index.threshold=10                # Crash threshold (%)
market.thread.pool.size=20               # Thread pool size
market.shutdown.timeout.seconds=10       # Shutdown timeout
market.initial.stock.quantity=50         # Shares per stock type
# Stock Price Modifiers
stock.buy.price.modifier.min=1           # Price increase on buy (min)
stock.buy.price.modifier.max=1.9         # Price increase on buy (max)
stock.sell.price.modifier.min=0.1        # Price decrease on sell (min)
stock.sell.price.modifier.max=1          # Price decrease on sell (max)
# Market Events
event.price.drop.min=0.95                # Event drop range (1-5%)
event.price.drop.max=0.99
event.price.rise.min=1.01                # Event rise range (1-5%)
event.price.rise.max=1.05
```

## Running the Application

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Build

```bash
mvn clean compile
```

### Run

```bash
mvn spring-boot:run
```

Or directly with Java:

```bash
java -cp target/classes ua.foxminded.stock_exchange.StockExchangeApplication
```

## Example Output

```
14:10:43.123 [main] INFO  StockMarket - Trading started! Market index: 389.45
14:10:43.456 [Broker-Thread-Broker-1] INFO  Broker - Broker-1 started trading with capital: 10000.00
14:10:43.789 [Broker-Thread-Broker-1] INFO  Broker - Broker-1 bought AAPL at price 235.86
14:10:44.123 [main] INFO  StockMarket - External event PRICE_RISE occurred, all stock prices changed to 2.45%
14:10:44.456 [main] INFO  StockMarket - Market index updated: 398.99
...
14:15:30.789 [main] WARN  StockMarket - Stock Market has crashed!
14:15:30.890 [main] WARN  StockMarket - Index dropped by 12.50% (threshold: 10%)
```

## Technologies Used

- **Java 17**: Core language
- **Spring Boot 3.5.7**: Framework (for dependency management)
- **SLF4J 2.0.17**: Logging facade
- **Logback 1.5.20**: Logging implementation
- **Maven**: Build tool

## Project Statistics

- **30 Stock Types**: AAPL, MSFT, NVDA, AMZN, GOOGL, META, and more
- **1,500 Total Shares**: 50 shares per stock type
- **20 Concurrent Brokers**: Simulating real market activity
- **Real-time Updates**: Every second

## Future Improvements

- [ ] Web dashboard for real-time monitoring
- [ ] Trading strategies (aggressive, conservative)
- [ ] Historical data tracking and analysis
- [ ] REST API for external integration
- [ ] Database persistence for transaction history
- [ ] Market opening/closing hours
- [ ] Stock dividends
- [ ] Limit orders and stop-loss orders

## License

This project is a simulation for educational purposes.

## Author

Developed as part of FoxMinded learning program.

## Getting started

To make it easy for you to get started with GitLab, here's a list of recommended next steps.

Already a pro? Just edit this README.md and make it your own. Want to make it
easy? [Use the template at the bottom](#editing-this-readme)!

## Add your files

- [ ] [Create](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#create-a-file)
  or [upload](https://docs.gitlab.com/ee/user/project/repository/web_editor.html#upload-a-file) files
- [ ] [Add files using the command line](https://docs.gitlab.com/ee/gitlab-basics/add-file.html#add-a-file-using-the-command-line)
  or push an existing Git repository with the following command:

```
cd existing_repo
git remote add origin https://git.foxminded.ua/foxstudent108029/stock-exchange.git
git branch -M main
git push -uf origin main
```

## Integrate with your tools

- [ ] [Set up project integrations](https://git.foxminded.ua/foxstudent108029/stock-exchange/-/settings/integrations)

## Collaborate with your team

- [ ] [Invite team members and collaborators](https://docs.gitlab.com/ee/user/project/members/)
- [ ] [Create a new merge request](https://docs.gitlab.com/ee/user/project/merge_requests/creating_merge_requests.html)
- [ ] [Automatically close issues from merge requests](https://docs.gitlab.com/ee/user/project/issues/managing_issues.html#closing-issues-automatically)
- [ ] [Enable merge request approvals](https://docs.gitlab.com/ee/user/project/merge_requests/approvals/)
- [ ] [Set auto-merge](https://docs.gitlab.com/ee/user/project/merge_requests/merge_when_pipeline_succeeds.html)

## Test and Deploy

Use the built-in continuous integration in GitLab.

- [ ] [Get started with GitLab CI/CD](https://docs.gitlab.com/ee/ci/quick_start/index.html)
- [ ] [Analyze your code for known vulnerabilities with Static Application Security Testing (SAST)](https://docs.gitlab.com/ee/user/application_security/sast/)
- [ ] [Deploy to Kubernetes, Amazon EC2, or Amazon ECS using Auto Deploy](https://docs.gitlab.com/ee/topics/autodevops/requirements.html)
- [ ] [Use pull-based deployments for improved Kubernetes management](https://docs.gitlab.com/ee/user/clusters/agent/)
- [ ] [Set up protected environments](https://docs.gitlab.com/ee/ci/environments/protected_environments.html)

***

# Editing this README

When you're ready to make this README your own, just edit this file and use the handy template below (or feel free to
structure it however you want - this is just a starting point!). Thanks
to [makeareadme.com](https://www.makeareadme.com/) for this template.

## Suggestions for a good README

Every project is different, so consider which of these sections apply to yours. The sections used in the template are
suggestions for most open source projects. Also keep in mind that while a README can be too long and detailed, too long
is better than too short. If you think your README is too long, consider utilizing another form of documentation rather
than cutting out information.

## Name

Choose a self-explaining name for your project.

## Description

Let people know what your project can do specifically. Provide context and add a link to any reference visitors might be
unfamiliar with. A list of Features or a Background subsection can also be added here. If there are alternatives to your
project, this is a good place to list differentiating factors.

## Badges

On some READMEs, you may see small images that convey metadata, such as whether or not all the tests are passing for the
project. You can use Shields to add some to your README. Many services also have instructions for adding a badge.

## Visuals

Depending on what you are making, it can be a good idea to include screenshots or even a video (you'll frequently see
GIFs rather than actual videos). Tools like ttygif can help, but check out Asciinema for a more sophisticated method.

## Installation

Within a particular ecosystem, there may be a common way of installing things, such as using Yarn, NuGet, or Homebrew.
However, consider the possibility that whoever is reading your README is a novice and would like more guidance. Listing
specific steps helps remove ambiguity and gets people to using your project as quickly as possible. If it only runs in a
specific context like a particular programming language version or operating system or has dependencies that have to be
installed manually, also add a Requirements subsection.

## Usage

Use examples liberally, and show the expected output if you can. It's helpful to have inline the smallest example of
usage that you can demonstrate, while providing links to more sophisticated examples if they are too long to reasonably
include in the README.

## Support

Tell people where they can go to for help. It can be any combination of an issue tracker, a chat room, an email address,
etc.

## Roadmap

If you have ideas for releases in the future, it is a good idea to list them in the README.

## Contributing

State if you are open to contributions and what your requirements are for accepting them.

For people who want to make changes to your project, it's helpful to have some documentation on how to get started.
Perhaps there is a script that they should run or some environment variables that they need to set. Make these steps
explicit. These instructions could also be useful to your future self.

You can also document commands to lint the code or run tests. These steps help to ensure high code quality and reduce
the likelihood that the changes inadvertently break something. Having instructions for running tests is especially
helpful if it requires external setup, such as starting a Selenium server for testing in a browser.

## Authors and acknowledgment

Show your appreciation to those who have contributed to the project.

## License

For open source projects, say how it is licensed.

## Project status

If you have run out of energy or time for your project, put a note at the top of the README saying that development has
slowed down or stopped completely. Someone may choose to fork your project or volunteer to step in as a maintainer or
owner, allowing your project to keep going. You can also make an explicit request for maintainers.
