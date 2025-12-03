# Receiving messages

## Sample messages

Messages vary depending on type.

### Sample text message

```json
{
  "specversion": "1.0",
  "id": "aee5f102-e067-4e8a-bd6f-53e02a457431",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2023-11-26T20:47:31.063+01:00",
  "data": {
    "clientMessageUniqueId": "e964fdaa-16a2-4c8c-869d-ae4a459b3d17",
    "destination": "7212979158713507",
    "channel": "INSTAGRAM",
    "tenantId": "4166be4b-65bc-40d2-b88e-f97616014215",
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "messageTime": 1701028050995,
    "message": {
      "type": "text",
      "text": "test"
    }
  }
}
```

### Sample image message

```json
{
  "specversion": "1.0",
  "id": "8424c4d4-d6a4-43c6-b3ce-061b7bfc1c82",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2024-01-02T07:15:47.982+01:00",
  "data": {
    "clientMessageUniqueId": "1e828079-d666-47cf-a498-de390955f4c0",
    "destination": "7212979158713507",
    "channel": "INSTAGRAM",
    "tenantId": "0166be4b-65bc-40d2-b88e-f97616014215",
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "messageTime": 1704176147596,
    "message": {
      "type": "image",
      "media": [{
        "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
      }
      ],
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
    }
  }
}
```
### Sample video message

```json
{
  "specversion": "1.0",
  "id": "8424c4d4-d6a4-43c6-b3ce-061b7bfc1c82",
  "source": "sms-portal-whatsapp",
  "type": "com.telxira.sms-portal.events.IncomingMessage",
  "datacontenttype": "application/json",
  "time": "2024-01-02T07:15:47.982+01:00",
  "data": {
    "clientMessageUniqueId": "1e828079-d666-47cf-a498-de390955f4c0",
    "destination": "7212979158713507",
    "channel": "INSTAGRAM",
    "tenantId": "0166be4b-65bc-40d2-b88e-f97616014215",
    "accountId": "4166be4b-65bc-40d2-b88e-f97616014216",
    "messageTime": 1704176147596,
    "message": {
      "type": "video",
      "media": [{
        "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
      }
      ],
      "mediaUrl": "https://whatsapp.dev.telxira.io/api/media/1e828079-d666-47cf-a498-de390955f4c0"
    }
  }
}
```