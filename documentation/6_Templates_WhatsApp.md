# Templates

The service allows for using templates for communication by WhatsApp channel.

## Registration of template
For Creating and managing existing templates in WhatsApp is created ``TemplateWhatsAppController``:
- [Template WhatsApp Controller in Swagger UI](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/template-whats-app-controller)

Alternatively, you can use the WhatsApp Manager to manually create templates.
- [WhatsApp Manager Guide](https://www.facebook.com/business/help/2055875911147364?id=2129163877102343)

After adding manual templates is needed to synchronize templates with account to have most recent changes. 
- [WhatsApp Template Synchronization in Swagger UI](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/whats-app-template-controller)

You can also get a specific template directly from whatsApp by account and name using (answer list contains answers for all register languages that's are on the account)
- [WhatsApp Template Information in Swagger UI](https://whatsapp.dev.telxira.io/webjars/swagger-ui/index.html#/whats-app-template-controller/getTemplateByNameForAccount)

## Create and Manage Templates

### Prerequisites
- The Template can only be edited when it is in a state of Approved, Rejected, or Paused.
- A template can be edited once per day, up to 10 times per month.
- Message template in a specific language when creating a template.

### Workflow Diagram
```mermaid
sequenceDiagram
    actor S as SenderApp
    participant M as MetaChannel
    actor EW as ExternalWhatsAppService
    S ->>+ M : createTemplate
    M -->>- EW : 
    EW ->>+ M : createTemplate
    M ->>+ S : createTemplate

    EW ->>+ M : templateStatusUpdate
```
### Template Create Request

The Json value of ``message`` in POST request for creating whatsApp templates is the same as written in the documentation of WhatsAppTemplates:
- [Creating templates for WhatsApp](https://developers.facebook.com/docs/whatsapp/business-management-api/message-templates#creating-templates)
with two differences. We're using allow_category_change as false always. Also, all json field names are in camelCase not snakeCase.

#### Example Create Template Requests
```json
{
  "externalAccountId": "f1faa790-6bb3-11ee-9c26-00090ffe0001",
  "message": {
    "name": "templateName",
    "language": "en",
    "category": "UTILITY",
    "components": [
      {
        "type": "BODY",
        "text": "Part one of text message: {{1}}. And now we have part two also: {{2}}.",
        "example": {
          "bodyText": [
            [
              "EXAMPLE TEXT ONE",
              "EXAMPLE TEXT TWO"
            ]
          ]
        }
      },
      {
        "type": "BUTTONS",
        "buttons": [
          {
            "type": "URL",
            "text": "Contact US",
            "url": "https://telxira.com/contact-us/"
          }
        ]
      }
    ]
  }
}
```
### Template Status 
Based on the outcome of category validation and template review by the External WhatsApp Service, template's status is change to one of the following values:

- APPROVED — The template has passed template review and been approved, and can now be sent in template messages.
- PENDING — The template passed category validation and is undergoing template review.
- REJECTED — The template failed category validation or template review. You can request the rejected_reason field on the template to get the reason.


## Sending Messages
Sending messages is made in the same manner as for the rest of the message types.
To send a Template message:
1. Set the value of `message.type` to `template[whatsApp]`.
2. The name and languageCode keys must match the registered template for an account in WhatsApp in chosen languageCode and need to be in the database.
3. Components need to fill the example places for register template. For all construction of the templates, all json constructions are at:
- [Component construction for sending templates for WhatsApp](https://developers.facebook.com/docs/whatsapp/cloud-api/guides/send-message-templates/)
  like for registration part all field names are in camelCase not snakeCase.

### Example Sending Message With Template Requests
#### Sample template message with 2 simple text changes in register template

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "interactive",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[whatsapp]",
      "name": "telxira",
      "languageCode": "en",
      "components": [
        {
          "type": "body",
          "parameters": [
            {
              "type": "text",
              "text": "body text to replace"
            },
            {
              "type": "text",
              "text": "order number to replace"
            }
          ]
        }
      ]
    }
  }
}
```
#### Sample template message with coupon code and redirection into website

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "interactive",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[whatsapp]",
      "name": "test_template_utility_with_buttons",
      "languageCode": "en",
      "components": [
        {
          "type": "header",
          "parameters": [
            {
              "type": "text",
              "text": "header text to replace"
            }
          ]
        },
        {
          "type": "body",
          "parameters": [
            {
              "type": "text",
              "text": "body text to replace"
            }
          ]
        },
        {
          "type": "button",
          "parameters": [
            {
              "type": "coupon_code",
              "couponCode": "code123"
            }
          ],
          "index": 0,
          "subType": "copy_code"
        }
      ]
    }
  }
}
```

#### Sample template message with fast reply and media - image

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "interactive",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[whatsapp]",
      "name": "test_for_fast_reply_with_image",
      "languageCode": "en",
      "components": [
        {
          "type": "header",
          "parameters": [
            {
              "type": "image",
              "image": {
                "link": "https://example.com/image.png"
              }
            }
          ]
        },
        {
          "type": "body",
          "parameters": [
            {
              "type": "text",
              "text": "body text to replace"
            }
          ]
        },
        {
          "type": "button",
          "parameters": [
            {
              "type": "payload",
              "payload": "text which will be return after pressing"
            }
          ],
          "index": 0,
          "subType": "quick_reply"
        }
      ]
    }
  }
}
```

## Receiving Messages
In general, you can't receive incoming message of template type. 

One thing to mention is received message for added buttons in template messages with a payload.
The return value is :

```json
{
	"specversion": "1.0",
	"id": "04a7d278-7aea-4f0c-b7b5-8fd77f5b6d1c",
	"source": "sms-portal-whatsapp",
	"type": "com.telxira.sms-portal.events.IncomingMessage",
	"datacontenttype": "application/json",
	"time": "2023-12-22T07:46:22.677+01:00",
	"data": {
		"clientMessageUniqueId": "e2c579d9-9898-4233-b5d7-5f77b8f55g00",
		"destination": "+48123456789",
		"channel": "WHATSAPP",
		"tenantId": "f1faa790-6bb3-11ee-9c26-00090ffe0000",
		"accountId": "f1faa790-6bb3-11ee-9c26-00090ffe0001",
		"messageTime": 1703227582648,
		"message": {
			"type": "button",
			"button": {
				"payload": "payload text",
				"text": "text visible for client"
			}
		}
	}
}
```



