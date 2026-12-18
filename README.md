# cis2232_f26_project_baird_richard

OSRS Gold Management Application

Launched via OSRSApplication java class.

## Description

| Description |
|---|
| This project allows a user to manage customer orders associated with purchasing Old School RuneScape (OSRS) gold. The cost of each purchase is calculated based on the amount of gold requested by the customer. |
| The user can create customer records by providing a username, OSRS character name, email address, address and the amount of gold they wish to purchase. Each username must be unique, all fields are required, and a minimum purchase of 1,000 gold is enforced. |
| The user can view, add, update, delete and search customer records. Customer information is stored in a MySQL database using Spring Data JPA. |
| The application provides a reporting dashboard displaying the total number of customers, total gold purchased, total sales revenue and average gold purchased per customer. |
| The application also provides a Grand Exchange item price lookup feature using pricing information retrieved from the external OSRS Wiki API. |
| The application is developed using Java, Spring Boot, Thymeleaf, HTML, CSS, JavaScript and MySQL. |

## Fields

| Name | Data Type | Description |
|---|---|---|
| ID | Long | The automatically generated unique customer ID (PK). |
| User Name | String | The unique username associated with the customer. |
| Character Name | String | The customer's Old School RuneScape character name. |
| Email | String | The customer's email address. |
| Address | String | The customer's address. |
| Gold Purchase Amount | Long | The amount of OSRS gold the customer wishes to purchase. |

## Calculation

| Calculation |
|---|
| Once the user enters the required information, the application can calculate the cost associated with purchasing OSRS gold. |
| Purchase Cost = Gold Purchase Amount × Gold Rate |
| The fixed gold rate is $0.00000025 per unit of OSRS gold. |
| The minimum purchase amount is 1,000 gold. |
| The purchase cost is calculated by the application rather than stored in the database. |

### Calculation examples

| Gold Purchase Amount | Calculation | Total Cost |
|---:|---|---:|
| 1,000,000 | 1,000,000 × 0.00000025 | $0.25 |
| 5,000,000 | 5,000,000 × 0.00000025 | $1.25 |
| 10,000,000 | 10,000,000 × 0.00000025 | $2.50 |
| 100,000,000 | 100,000,000 × 0.00000025 | $25.00 |
| 1,000,000,000 | 1,000,000,000 × 0.00000025 | $250.00 |

For example, if a customer wishes to purchase 50 million OSRS gold:

Purchase Cost = 50,000,000 × 0.00000025

Purchase Cost = $12.50

## Sprint 2 - Customer Sales Reporting

### Purpose

Allows the user to view customer purchase information and overall sales statistics through the OSRS Gold Management reporting dashboard.

### Inputs

The reporting dashboard retrieves existing customer records. No additional user input is required to calculate the overall sales statistics.

### Output (displayed on screen)

The reporting dashboard (`/osrs-reports.html`) displays:

- Total number of customers.
- Total amount of OSRS gold purchased.
- Total sales revenue.
- Average amount of gold purchased per customer.

### Report calculations

| Report | Calculation |
|---|---|
| Total Customers | Number of customer records |
| Total Gold | Sum of all customer gold purchase amounts |
| Total Sales | Total gold purchased × 0.00000025 |
| Average Gold | Total gold purchased ÷ number of customers |

If no customer records exist, the average gold purchased is displayed as zero to prevent division by zero.

## Sprint 3 - Customer CRUD with Spring Data JPA and Validation

### Purpose

Allows the user to manage customer records within the OSRS Gold Management application. Customers can be viewed, added, updated, deleted and searched.

Customer records are stored in the `customers` table of the `osrs_gold` MySQL database.

### Functionality

| Function | Page | Description |
|---|---|---|
| List | `/customers` | Displays all existing customer records. |
| Add | `/customers/new` | Displays a blank form for creating a customer. |
| Update | `/customers/{username}/edit` | Displays a form populated with the customer's existing information. |
| Delete | Delete button on customer list | Removes the selected customer from the database. |
| Search | `/customers?search=...` | Displays customers matching a username or character name. |
| Dashboard | `/osrs-reports.html` | Displays overall customer and sales statistics. |

After successfully adding, updating or deleting a customer through the MVC controller, the user is redirected to the customer listing page.

### Fields

| Field | Input | Rules |
|---|---|---|
| User Name | Text | Required, unique, maximum 80 characters. |
| Character Name | Text | Required, maximum 80 characters. |
| Email | Text | Required, valid email format, maximum 254 characters. |
| Address | Text | Required, maximum 255 characters. |
| Gold Purchase Amount | Number | Required, must be a positive whole number and at least 1,000. |

### Validation

Validation is performed using Jakarta Validation annotations within the Customer entity and additional business validation within the CustomerService class.

If validation fails, the invalid customer information is not saved.

- All customer fields are required.
- Email addresses must follow a valid email format.
- Usernames must be unique when creating customers.
- Gold purchase amounts must be positive numbers.
- Customers must purchase a minimum of 1,000 gold.
- Existing customer usernames and IDs are preserved when updating customer records.

### Customer search

Customers can be searched using either their username or OSRS character name.

The search supports partial matches and is case-insensitive.

For example, searching for "dragon" could return customers with character names such as "DragonKnight" or "BlueDragon".

Leaving the search field empty returns all customer records.

Searching is performed using a custom Spring Data JPA repository method.

## Sprint 4 - REST API, GraphQL and API Testing

### Purpose

Provides additional methods of accessing and managing customer information without requiring users to interact directly with the main website.

The application provides REST and GraphQL endpoints that communicate with the same service layer and MySQL database used by the MVC application.

### REST API functionality

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users` | Retrieves all customers. |
| GET | `/api/users/{username}` | Retrieves an individual customer. |
| GET | `/api/users?search=...` | Searches for matching customers. |
| POST | `/api/users` | Creates a new customer. |
| PUT | `/api/users/{username}` | Updates an existing customer. |
| DELETE | `/api/users/{username}` | Deletes an existing customer. |
| GET | `/api/reports/summary` | Retrieves overall sales statistics. |

Customer information is submitted and returned using JSON.

### HTTP response codes

| Response Code | Description |
|---|---|
| 200 OK | Request completed successfully. |
| 201 Created | Customer successfully created. |
| 204 No Content | Customer successfully deleted. |
| 400 Bad Request | Invalid customer information was submitted. |
| 401 Unauthorized | Authentication is missing or invalid. |
| 404 Not Found | The requested customer does not exist. |
| 409 Conflict | The submitted username already exists. |

### REST API client

A browser-based REST API client is available at `/api-client.html`.

The client provides an interface for interacting with the application's REST API without requiring direct database access.

### Swagger

Swagger provides interactive documentation for the application's REST API endpoints.

Swagger is available at:

`http://localhost:8080/swagger-ui/index.html`

Swagger allows the user to view available endpoints, submit requests and inspect JSON responses and HTTP status codes.

### GraphQL

GraphQL provides an alternative method of retrieving and creating customer records.

The GraphiQL interface is available at:

`http://localhost:8080/graphiql`

| Operation | Type | Description |
|---|---|---|
| customers | Query | Retrieves existing customer records. |
| addCustomer | Mutation | Creates a new customer record. |

GraphQL allows the user to specify which customer fields should be returned in the response.

Customer information submitted through GraphQL is validated before being saved to the database.

### Postman

Postman is used to test REST API functionality, including retrieving, creating, updating and deleting customers, submitting invalid customer information and retrieving sales reports.

## Sprint 5 - Security, External API Integration and Unit Testing

### Purpose

Extends the OSRS Gold Management application by introducing JWT authentication, external API communication, automated testing and improved application documentation.

### JWT authentication

Spring Security is used to configure the application as an OAuth2 resource server using JSON Web Tokens (JWT).

The following endpoint requires authentication:

`GET /api/secure/users`

| Authentication | Result |
|---|---|
| No JWT provided | 401 Unauthorized |
| Invalid JWT provided | 401 Unauthorized |
| Expired JWT provided | 401 Unauthorized |
| Valid JWT provided | 200 OK and customer records returned |

JWT tokens are verified using the HS256 signing algorithm and the expected issuer `osrs-classroom`.

A local Python script is provided to generate demonstration tokens.

This security configuration is intended for classroom demonstration purposes. Other application endpoints remain publicly accessible, and the application does not implement a complete OAuth2 authorization server or production login system.

### OSRS Grand Exchange price lookup

The application allows users to search for Old School RuneScape items and view their latest available Grand Exchange pricing information.

The price lookup page is available at:

`http://localhost:8080/osrs-prices.html`

### Inputs

| Input | Type | Description |
|---|---|---|
| Item Name | Text | The full or partial name of an OSRS item. |

### Output (displayed on screen)

Matching item information includes:

- Item name.
- Item ID.
- Item icon.
- Membership requirement.
- Latest available high price.
- Latest available low price.
- Price timestamps.

Searches are case-insensitive, results are sorted alphabetically, and a maximum of 50 matching items are returned.

### External API

The application retrieves item information from the OSRS Wiki pricing API.

| External Endpoint | Description |
|---|---|
| `/mapping` | Retrieves item names, IDs, icons and membership information. |
| `/latest` | Retrieves the latest available item prices and timestamps. |

Google Gson is used to process the JSON responses. Item information and pricing information are combined using the unique OSRS item ID.

### API caching

External API responses are cached in memory for five minutes.

When a user searches for an item, the application checks whether valid cached information exists. If the cache is still valid, the existing information is reused. Otherwise, fresh information is downloaded from the OSRS Wiki API.

Caching reduces unnecessary external API requests and improves application performance.

### Unit testing

JUnit is used to perform automated testing of application functionality.

Testing covers application business logic and REST API behaviour.

Tests can be executed through IntelliJ IDEA or by using the following Maven command:

`mvn test`

### Internal documentation

Java classes, methods, constructors and important attributes are documented using Javadoc and internal comments.

Documentation explains the purpose of each application component, its parameters, return values and important business logic.

### Application architecture

| Component | Responsibility |
|---|---|
| Entity | Represents customer information stored in the database. |
| Repository | Performs database operations using Spring Data JPA. |
| Service | Handles business logic and customer validation. |
| MVC Controllers | Manage website navigation and customer forms. |
| REST Controllers | Provide REST API functionality and sales reporting. |
| GraphQL Controller | Provides GraphQL queries and mutations. |
| Security Configuration | Configures JWT authentication. |
| Thymeleaf Templates | Provide the application's user interface. |
| MySQL Database | Provides persistent customer data storage. |

The application uses a layered architecture to separate the user interface, business logic and database operations.
