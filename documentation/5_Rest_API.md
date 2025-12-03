# REST API Documentation

### Meta Account Management - [Swagger](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/meta-account-controller)

### WhatsApp Company Profile -[WhatsApp](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/whats-app-company-profile-controller)

1. Retrieve information
   from [GET getBusinessProfile](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/whats-app-company-profile-controller/getBusinessProfile)
2. Change fields
3. Send
   a [POST updateBusinessProfile](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/whats-app-company-profile-controller/updateBusinessProfile)

### Messenger Company Profile - [Swagger](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/messenger-company-profile-controller)

1. Retrieve information
   from [GET getBusinessProfile](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/messenger-company-profile-controller/getBusinessProfile_1)
2. Change fields
3. Send
   a [POST updateBusinessProfile](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/messenger-company-profile-controller/updateBusinessProfile_1)

### Media - [Swagger](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/media-controller)

To retrieve media from a message, send
a [GET getMedia](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/media-controller/getMedia)

### Filter Destination - [Swagger](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/filtering-destination-controller)

#### Create destination filtering rule

[POST createFiltering](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/filtering-destination-controller/createDestination)

#### Delete destination filtering rule

[DELETE deleteFiltering](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/filtering-destination-controller/deleteFilterDestination)

#### Update destination filtering rule

[PUT updateFiltering](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/filtering-destination-controller/updateDestination)

#### Retrieve all filtering rules for an account

[GET retrieveFiltersFromAccount](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/account-filtering-destination-controller/getAllDestinations)
## Working on Accounts

### Create Account

To create account, send a [POST createAccount](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/meta-account-controller/createAccount)

fields `token` and `businessAccountId`, `metaAppId`, `source`, `appId` are values that need to be obtained from Meta Developers page

### Update Account

To update account, send a [PUT updateAccount](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/meta-account-controller/updateAccount)

## Working on Campaign

### Campaign statistics

To get specific campaign statistics, send a [GET retrieveCampaignStatistics](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/campaigns-info-controller/retrieveCampaignStatistics)

### Campaign logs

To retrieve campaign messages logs, send a [GET retrieveCampaignLogs](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/campaigns-info-controller/retrieveCampaignLogs)