# Sending Messages Messenger

## Sample messages

The `campaignId` key is optional. If set, the message will be a campaign message.

### Sample text message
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
    "destination": "7212979158713507",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "text",
      "text": "Text message content"
    }
  }
} 
```
### Sample image message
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
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "destination": "7212979158713507",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "image",
      "mediaUrl": "https://t4.ftcdn.net/jpg/01/43/42/83/360_F_143428338_gcxw3Jcd0tJpkvvb53pfEztwtU9sxsgT.jpg"
    }
  }
} 
```
### Sample video message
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
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014244",
    "destination": "7212979158713507",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "video",
      "mediaUrl": "https://samplelib.com/lib/preview/mp4/sample-30s.mp4"
    }
  }
}
```
### Sample document message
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
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "clientMessageUniqueId": "4166be4b-65bc-40d2-b88e-f97616014244",
    "destination": "7212979158713507",
    "trackingData": "a key to track messages, statuses and responses",
    "campaignId": 123,
    "message": {
      "type": "document",
      "mediaUrl": "https://www.africau.edu/images/default/sample.pdf"
    }
  }
}
```
