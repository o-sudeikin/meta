# Sending Messages

The service allows for sending messages to all Meta channels.

#### Queue name:
- `sms.portal.whatsapp.send-message.queue`

```mermaid
flowchart TD
    C[Meta Channel]
    C --> D[WhatsApp]
    C --> E[Instagram]
    C --> F[Messenger]
```

- [Sending Messages Instagram ](3_Sending_Messages_Instagram.md)

- [Sending Messages Messenger](3_Sending_Messages_Messenger.md)

- [Sending Messages WhatsApp](3_Sending_Messages_WhatsApp.md)


