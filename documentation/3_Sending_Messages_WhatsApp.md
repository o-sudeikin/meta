# Sample messages

Messages vary depending on type.

The `campaignId` key is optional. If set, the message will be a campaign message.

## Sample text message

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "text",
      "text": "Text message content"
    }
  }
} 
```

## Sample image message

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "image",
      "mediaUrl": "https://example.com/sample.jpg",
      "caption": "an optional caption"
    }
  }
} 
```

## Sample video message

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "video",
      "mediaUrl": "https://example.com/sample.mp4",
      "caption": "an optional caption"
    }
  }
} 
```

## Sample document message

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "document",
      "mediaUrl": "https://example.com/link/to/dummy.pdf",
      "filename": "file_name.pdf",
      "caption": "an optional caption"
    }
  }
} 
```

## Sample location message

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.OutgoingMessage",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "channel": "WHATSAPP",
    "accountId": "3d885f1a-e465-423f-8781-db58059dbfda",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014252",
    "destination": "+48123456789",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "location",
      "latitude": "53.0105693",
      "longitude": "18.6039894",
      "name": "Nicolaus Copernicus Monument in Toruń",
      "address": "Toruń, Poland"
    }
  }
} 
```

## Sample button interactive message with image header type

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "interactive",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "accountId": "00000000-1111-0000-0000-000000000000",
    "clientMessageUniqueId": "00000000-2023-0011-0009-000000000001",
    "destination": "+48123456789",
    "campaignId": 123,
    "message": {
      "type": "BUTTON",
      "header": {
        "type": "IMAGE",
        "image": {
          "link": "https://example.com/image.jpg"
        }
      },
      "body": {
        "text": "BUTTON_TEXT"
      },
      "action": {
        "buttons": [
          {
            "type": "REPLY",
            "reply": {
              "id": "UNIQUE_BUTTON_ID_1",
              "title": "BUTTON_TITLE_1"
            }
          }
        ]
      }
    }
  }
}
```

## Sample button interactive message with video header type

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "interactive",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "accountId": "00000000-1111-0000-0000-000000000000",
    "clientMessageUniqueId": "00000000-2023-0011-0009-000000000001",
    "destination": "+48123456789",
    "campaignId": 123,
    "message": {
      "type": "interactive",
      "interactive": {
        "type": "BUTTON",
        "header": {
          "type": "VIDEO",
          "video": {
            "link": "https://example.com/video.mp4"
          }
        },
        "body": {
          "text": "BUTTON_TEXT"
        },
        "action": {
          "buttons": [
            {
              "type": "REPLY",
              "reply": {
                "id": "UNIQUE_BUTTON_ID_1",
                "title": "BUTTON_TITLE_1"
              }
            }
          ]
        }
      }
    }
  }
}
```

## Sample button interactive message with document header type

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "interactive",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "accountId": "00000000-1111-0000-0000-000000000000",
    "clientMessageUniqueId": "00000000-2023-0011-0009-000000000001",
    "destination": "+48123456789",
    "campaignId": 123,
    "message": {
      "type": "interactive",
      "interactive": {
        "type": "BUTTON",
        "header": {
          "type": "DOCUMENT",
          "document": {
            "link": "https://example.com/image.png",
            "filename": "newspaper.png"
          }
        },
        "body": {
          "text": "BUTTON_TEXT"
        },
        "action": {
          "buttons": [
            {
              "type": "REPLY",
              "reply": {
                "id": "UNIQUE_BUTTON_ID_1",
                "title": "BUTTON_TITLE_1"
              }
            }
          ]
        }
      }
    }
  }
}
```

## Sample list interactive message with text header type

```json
{
  "specversion": "1.0",
  "id": "3cada5f2-c285-4bca-81c0-73982ac634c2",
  "source": "sms-portal-whatsapp",
  "type": "interactive",
  "datacontenttype": "application/json",
  "time": "2023-09-18T10:28:32.865+02:00",
  "data": {
    "accountId": "00000000-1111-0000-0000-000000000000",
    "clientMessageUniqueId": "00000000-2023-0011-0009-000000000001",
    "destination": "+48123456789",
    "campaignId": 123,
    "message": {
      "type": "interactive",
      "interactive": {
        "type": "LIST",
        "header": {
          "type": "TEXT",
          "text": "your-header-content"
        },
        "body": {
          "text": "BUTTON_TEXT"
        },
        "action": {
          "button": "cta-button-content",
          "sections": [
            {
              "title": "",
              "rows": [
                {
                  "id": "1",
                  "title": "1",
                  "description": "1"
                }
              ]
            }
          ]
        }
      }
    }
  }
}
```
## Sample template message

Sample messages for templates are at:
- [Templates in WhatsApp](6_Templates_WhatsApp.md)