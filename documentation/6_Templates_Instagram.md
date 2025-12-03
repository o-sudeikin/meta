# Templates

The service allows for using templates for communication by Instagram channel.

## Registration of template

In Instagram channel you don't have the template registration step.

## Sending Messages
Sending messages is made in the same manner as for rest of the message types.

To send a Template message:
1. Set the value of `message.type` to `template[messenger]`.
2. Construction payload needed to be as written in documentation for Instagram API
- [Component construction for sending templates for Instagram](https://developers.facebook.com/docs/messenger-platform/instagram)
  like for registration part all field names are in camelCase not snakeCase.

### Example Sending Message With Template Requests

#### Sample template message with simple text

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "INSTAGRAM",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "text",
      "payload": {
        "text": "TeXt SeNd?"
      }
    }
  }
}
```

#### Sample template message with redirecting

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "INSTAGRAM",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[messenger]",
      "payload": {
        "templateType": "generic",
        "elements": [
          {
            "title": "Welcome!",
            "imageUrl": "https://raw.githubusercontent.com/fbsamples/original-coast-clothing/main/public/looks/male-work.jpg",
            "subtitle": "We have the right hat for everyone.",
            "defaultAction": {
              "type": "web_url",
              "url": "https://www.originalcoastclothing.com"
            },
            "buttons": [
              {
                "type": "web_url",
                "url": "https://www.originalcoastclothing.com",
                "title": "View Website"
              },
              {
                "type": "postback",
                "title": "Start Chatting",
                "payload": "DEVELOPER_DEFINED_PAYLOAD"
              }
            ]
          }
        ]
      }
    }
  }
}
```
#### Sample template message with carousel

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "INSTAGRAM",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[messenger]",
      "payload": {
        "templateType": "generic",
        "elements": [
          {
            "title": "DOG",
            "imageUrl": "https://fastly.picsum.photos/id/237/200/300.jpg?hmac=TmmQSbShHz9CdQm0NkEjx1Dyh_Y984R9LpNrpvH2D_U",
            "subtitle": "We have the right dog for everyone.",
            "defaultAction": {
              "type": "web_url",
              "url": "https://www.originalcoastclothing.com/",
              "webviewHeightRatio": "tall"
            },
            "buttons": [
              {
                "type": "postback",
                "title": "DOG",
                "payload": "DOG"
              }
            ]
          },
          {
            "title": "Flower",
            "imageUrl": "https://www.gstatic.com/webp/gallery3/1.sm.png",
            "subtitle": "We have the right flower for everyone.",
            "defaultAction": {
              "type": "web_url",
              "url": "https://www.originalcoastclothing.com/",
              "webviewHeightRatio": "tall"
            },
            "buttons": [
              {
                "type": "postback",
                "title": "FLOWER",
                "payload": "FLOWER"
              }
            ]
          }
        ]
      }
    }
  }
}
```

## Receiving Messages
In general, you can't receive an incoming message of a template type.

One thing to mention is received message for added buttons in template messages with a payload.
The main problem is that Instagram doesn't return a message id to identify for which message is interactive response. 
For this case can be use payload part of the response message.  