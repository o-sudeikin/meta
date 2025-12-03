# Receiving Messages

The service allows for receiving messages to all Meta channels.

#### Queue name:
- `sms.portal.whatsapp.incoming.receive-message.queue`

```mermaid
flowchart TD
    C[Meta Channel]
    C --> D[WhatsApp]
    C --> E[Instagram]
    C --> F[Messenger]
```

- [Receiving Messages Instagram](4_Receiving_Messages_Instagram.md)

- [Receiving Messages Messenger](4_Receiving_Messages_Messenger.md)

- [Receiving Messages WhatsApp](4_Receiving_Messages_WhatsApp.md)


