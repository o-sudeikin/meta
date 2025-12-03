# Templates

The service allows for using templates for communication by Messenger channel.

## Registration of template

In Messenger channel, you don't have the template registration step.

## Sending Messages
Sending messages is made in the same manner as for the rest of the message types.

To send a Template message:
1. Set the value of `message.type` to `template[messenger]`.
2. Construction payload needed to be as written in documentation for Instagram API
- [Component construction for sending templates for Messenger](https://developers.facebook.com/docs/messenger-platform/send-messages/templates)
  like for registration part all field names are in camelCase not snakeCase.

### Example Sending Message With Template Requests

#### Sample template message with redirect

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "MESSENGER",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "9310609035622851",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[messenger]",
      "payload": {
        "templateType": "button",
        "text": "What do you want to do next?",
        "buttons": [
          {
            "type": "web_url",
            "title": "Visit Messenger",
            "url": "https://www.messenger.com"
          }
        ]
      }
    }
  }
}
```

#### Sample template message with coupon

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "MESSENGER",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "9310609035622851",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[messenger]",
      "payload": {
        "templateType": "coupon",
        "title": "10% off everything",
        "couponCode": "10PERCENT",
        "payload": "SHOW ME WHAT YOU GOT"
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
    "channel": "MESSENGER",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "9310609035622851",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[messenger]",
      "payload": {
        "templateType": "generic",
        "elements": [
          {
            "title": "DOG",
            "imageUrl": "http://test.com/img.jpg",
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
            "title": "CAT",
            "imageUrl": "http://test.com/img.jpg",
            "subtitle": "We have the right cat for everyone.",
            "defaultAction": {
              "type": "web_url",
              "url": "https://www.originalcoastclothing.com/",
              "webviewHeightRatio": "tall"
            },
            "buttons": [
              {
                "type": "postback",
                "title": "CAT",
                "payload": "CAT"
              }
            ]
          },
          {
            "title": "DOG",
            "imageUrl": "http://test.com/img.jpg",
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
            "title": "CAT",
            "imageUrl": "http://test.com/img.jpg",
            "subtitle": "We have the right cat for everyone.",
            "defaultAction": {
              "type": "web_url",
              "url": "https://www.originalcoastclothing.com/",
              "webviewHeightRatio": "tall"
            },
            "buttons": [
              {
                "type": "postback",
                "title": "CAT",
                "payload": "CAT"
              }
            ]
          }
        ]
      }
    }
  }
}
```

#### Sample template message with receipt

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "MESSENGER",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "9310609035622851",
    "trackingData": "a key to track messages, statuses and responses",
    "message": {
      "type": "template[messenger]",
      "payload": {
        "templateType": "receipt",
        "recipientName": "Name",
        "orderNumber": "12345678901",
        "currency": "USD",
        "paymentMethod": "Visa 2345",
        "orderUrl": "http://originalcoastclothing.com/order?order_id=123456",
        "timestamp": "1428444852",
        "address": {
          "street_1": "1 Hacker Way",
          "street_2": "",
          "city": "Menlo Park",
          "postalCode": "94025",
          "state": "CA",
          "country": "US"
        },
        "summary": {
          "subtotal": 75.0,
          "shippingCost": 4.95,
          "totalTax": 6.19,
          "totalCost": 56.14
        },
        "adjustments": [
          {
            "name": "New Customer Discount",
            "amount": 20
          },
          {
            "name": "$10 Off Coupon",
            "amount": 10
          }
        ],
        "elements": [
          {
            "title": "Classic White T-Shirt",
            "subtitle": "100% Soft and Luxurious Cotton",
            "quantity": 2,
            "price": 50,
            "currency": "USD",
            "imageUrl": "http://originalcoastclothing.com/img/whiteshirt.png"
          },
          {
            "title": "Classic Gray T-Shirt",
            "subtitle": "100% Soft and Luxurious Cotton",
            "quantity": 1,
            "price": 25,
            "currency": "USD",
            "imageUrl": "http://originalcoastclothing.com/img/grayshirt.png"
          }
        ]
      }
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
  "id": "afb77b1c-169b-4813-9c96-bd796d511308",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2023-12-28T12:03:15.273+01:00",
  "data": {
    "clientMessageUniqueId": "fec6c542-c28b-4a62-b0df-98b0471e1653",
    "destination": "6789755107787624",
    "channel": "MESSENGER",
    "tenantId": "f1faa790-6bb3-11ee-9c26-00090ffe0000",
    "accountId": "f1faa790-6bb3-11ee-9c26-00090ffe0002",
    "messageTime": 1703761395252,
    "message": {
      "type": "button",
      "button": {
        "payload": "PAYLOAD",
        "text": "text"
      }
    }
  }
}
```



