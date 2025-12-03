# Prerequisites

## Tenant - Account Workflow

### Tenant:

- Represents an entity (e.g., company) using Meta services.
- Each tenant has a unique identifier and tracks creation/update times.
- [Swagger UI](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/meta-tenant-controller)

### Account:

- Represents individual user accounts under a Meta Tenant.
- Stores account-specific details, such as IDs, names, and related business data.
- Linked to a specific Meta Tenant.
- Contains authentication tokens, app identifiers, and tracks creation/update times.
- Includes settings for conversation filtering and an account status flag for activation or deactivation.
- Accounts are designed for specific channels (channel)
- It possesses the identification necessary for webhook authorization (
  business_account_id,meta_app_id,from_phone_number_id)
- [Swagger UI](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/meta-account-controller)

### Relation:

- Meta chanel Account is linked to a specific Meta Tenant (many accounts can belong to one tenant).
- Target in service is linked to a specific Meta Account (many targets can belong to one account).

### Workflow Diagram

```mermaid
sequenceDiagram
    actor Client as TelXira Team
    participant Tenant as Meta Tenant
    participant Account as Meta Account
    Client ->>+ Tenant: Create tenant
    Tenant -->>- Client: Get Tenant ID
    Client ->>+ Account: Create Account for tenant
    Account -->>- Client: Get Account ID
```
## Meta Developer Account

1. Visit the Meta for Developers Website: Navigate to the [Meta for Developers](https://developers.facebook.com) website.

2. Log In or Create an Account: If you don't have an account, create one. Otherwise, log in with your existing
   credentials.

3. Access or Create an [App](https://developers.facebook.com/apps/): Go to your existing app or [create a new one](https://developers.facebook.com/apps/creation/).
While creating new one choose _Other_ and _Business_ as the app type.

4. Add a Meta Product: Within your app, select the option to add a product and choose the appropriate Meta channel.
    - For `WHATSAPP` channel set up _WhatsApp_ product.
    - For `MESSENGER` or `INSTAGRAM` channels set up _Messenger_ product.

5. Set Up: Follow the setup instructions, which may include providing a phone number for verification.
    - For `WHATSAPP` go to _WhatsApp > Configuration_ page.
        - In _Webhook_ section:
            - add callback URL as [described below](#webhook)
            - select `messages`, `template_category_update`, `message_template_status_update`, `message_template_quality_update` webhook fields
    - For `MESSENGER` go to _Messenger > Messenger API Settings_.
        - In _Configure webhooks_ section:
            - add callback URL as [described below](#webhook)
            - select `messages`, `message_deliveries`, `message_reads`, `messaging_postbacks`
    - For `INSTAGRAM` go to _Messenger > Instagram settings_.
        - In _Webhooks_ section:
            - add callback URL as [described below](#webhook)
            - select `messages`, `messaging_seen`, `messaging_postbacks` webhook subscriptions
    - For each channel a permanent token should be obtained and stored in Meta account in DB.
6. App ID, Phone Number ID, WhatsApp Business Account ID: In the project management panel, locate your App ID, Phone
   Number ID, and WhatsApp Business Account ID. Also, find the Page ID if necessary. These are essential for
   authenticating your application and must be stored securely, often in a database, for operational purposes.

### Webhook

- The webhook needs to be added to the appropriate product Meta on the Meta Developer platform.
    - Callback URL format: `<server.public.base.url>/api/{channel}/webhooks/{accountId}`
        - `server.public.base.url` can be configured in application.properties
        - Required
            - `channel` - Possible values: `messenger`,`instagram`,`whatsapp`
            - `accountId` - Account UUID
    - Verify token should be configured during account creation/updating.


## Authentication

Access to REST controllers is restricted to users that has apropriate ROLES and uses JWT token as an authentication
means.
In order to call endpoint, one has to add "Authorization" header with value "Bearer <the_jwt_token_here>". Username and
roles are taken
from token itself.

For development purposes, there is key value present in property files, based on which one can create and validate JWT
Token.
There are some dev tokens present in resources folder, but in order to create one, please use sms-portal-messaging-api
cli runner (i.e like this):

### In order to create internal JWT Token (SHA512 based, like in other backend apps) with specific customerUUID and roles:

```bash
java -jar target/sms-portal-messaging-api-0.0.1-SNAPSHOT.jar --spring.main.web-application-type=none --create_sha512_token --customer="customer-uuid" --roles="ROLE_ADMIN,ROLE_CHANNEL_WHATSAPP"
```

An example dev JWT token with admin and user roles valid till Thu Oct 24 2024:

```
eyJhbGciOiJIUzUxMiJ9.eyJyb2xlIjpbIlJPTEVfVVNFUiIsIlJPTEVfQURNSU4iLCJST0xFX0NIQU5ORUxfVklCRVIiLCJST0xFX0NIQU5ORUxfV0hBVFNBUFAiLCJST0xFX0NIQU5ORUxfR0JNIiwiUk9MRV9DSEFOTkVMX01FU1NFTkdFUiIsIlJPTEVfQ0hBTk5FTF9JTlNUQUdSQU0iLCJST0xFX0NIQU5ORUxfVEVMRUdSQU0iLCJST0xFX0NIQU5ORUxfU01TIl0sInRva2VuVVVJRCI6ImZjZThlMjU5LTIxYmEtNDcyMi04Y2UxLWE2NmE2NDJjMDY0NSIsImN1c3RvbWVyVVVJRCI6ImN1c3RvbWVyLXV1aWQiLCJzdWIiOiJjdXN0b21lci11dWlkIiwiaWF0IjoxNzA1Mzg5NDM4LCJleHAiOjE3MzY5MjU0Mzh9.GyGVvOCjNUcF1WKphe98FgfWN-0896TaaJ2uMhgSs8ShARhZ7EOTkVPCEr9Nh1gs1LJBOpPj5g4Fa7PingG3AQ
```

## RabbitMQ Queues and exchanges

Communication in the context of sending messages is done using RabbitMQ queues and exchanges.
So to send a message we send it to a queue named `sms.portal.whatsapp.outgoing.send-message.queue`

To facilitate service scalability and support for multiple resellers/environments, incoming messages from channels (
WhatsApp and others)
go into a fanout exchanges. The responsibility of the integrated application is to create the queue and bind it
to the proper exchange.

Thus, for a new received message, it is an exchange named `sms.portal.whatsapp.receive.message.fanout`, while
receiving statuses of sent messages is possible after
creating a queue and bind to an exchange named `sms.portal.whatsapp.outgoing.get.status.fanout`.

Each message arriving at the above exchanges has a header with the key 'appId',
the value of which is determined by the 'appId' field when the sending account is created.

In addition, messages sent by the fanout exchange have the property named contentType set
to `application/cloudevents+json`

For development and testing purposes, the user can force the creation of any queues configured in the properties files,
by toggling the `*.auto-create` flag (e.g. `whatsapp.rabbitmq.queues.get-status.auto-create`) to true.
These queues (as well as the exchanges) are created at application startup.

The status and receive queues are not automatically created by default so as not to spoil the production environment.

## Messages Channel Type

| Message Type\Channel | Instagram | Messenger | WhatsApp |
|----------------------|-----------|-----------|----------|
| Text                 | ✓         | ✓         | ✓        | 
| Video                | ✓         | ✓         | ✓        |
| Location             |           |           | ✓        | 
| Image                | ✓         | ✓         | ✓        | 
| Document             |           | ✓         | ✓        |
| Template             | ✓         | ✓         | ✓        |
| Interactive          |           |           | ✓        |
