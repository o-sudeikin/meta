# Processes 
Sequence diagrams illustrating the flow of incoming and outgoing messages in Meta Channel. These diagrams provide a visual representation of the interactions between the various components involved in the message handling process.
## Sending text message diagram
```mermaid
sequenceDiagram
    actor S as SenderApp
    participant MQ as sms.portal.whatsapp.outgoing.send-message.queue
    participant SE as sms.portal.whatsapp.get.status.fanout
    participant MC as MetaChannel
    actor EM as ExternalMetaService
    S -) MQ: sendMessage
    MQ -)+ MC: handle
    MC ->>+ EM: sendMessage
    EM -->>- MC: OK
    MC -)- SE: NEW
    SE -) S: handle
    EM ->>+ MC: webhook for status
    MC -)- SE: SENT
    SE -) S: handle
    EM ->>+ MC: webhook for status
    MC -)- SE: DELIVERED
    SE -) S: handle
    EM ->>+ MC: webhook for status
    MC -)- SE: READ
    SE -) S: handle

```
## Sending media message diagram
```mermaid
sequenceDiagram
    actor S as SenderApp
    participant FS as FileService
    participant MQ as sms.portal.whatsapp.outgoing.send-message.queue
    participant SE as sms.portal.whatsapp.get.status.fanout
    participant MC as MetaChannel
    actor EM as ExternalMetaService
    S ->>+ FS: uploadAttachment
    FS -->>- S: URL
    S -) MQ: sendMessage
    MQ -)+ MC: handle
    MC ->>+ EM: sendMessage
    EM -->>- MC: OK
    MC -)- SE: NEW
    SE -) S: handle
    EM ->>+ MC: getAttachmentFromUrl
    MC ->>+ FS: getAttachment
    FS -->>- MC: attachment
    MC -->>- EM: attachment
    EM ->>+ MC: webhook for status
    MC -)- SE: SENT
    SE -) S: handle
    EM ->>+ MC: webhook for status
    MC -)- SE: DELIVERED
    SE -) S: handle
    EM ->>+ MC: webhook for status
    MC -)- SE: READ
    SE -) S: handle
```

## Sending campaign text message diagram

```mermaid
sequenceDiagram
    actor S as SenderApp
    participant MQ as sms.portal.whatsapp.outgoing.send-message.queue
    participant MC as MetaChannel
    actor EM as ExternalMetaService
    S -) MQ: sendMessage
    MQ -)+ MC: handle
    MC ->>+ EM: sendMessage
    EM -->>- MC: OK
```

## Receive text message diagram

```mermaid
sequenceDiagram
    actor S as SenderApp
    participant ME as sms.portal.whatsapp.receive.message.fanout
    participant SQ as sms.portal.whatsapp.incoming.set-status.queue
    participant MC as MetaChannel
    actor EM as ExternalMetaService
    EM ->>+ MC: webhook for incoming message
    MC -)- ME: publish
    ME -) S: handle
    S -) SQ: markMessageAsRead
    SQ -)+ MC: handle
    MC ->>- EM: setStatus

```

## Receiving media message diagram
```mermaid
sequenceDiagram
    actor S as SenderApp
    participant ME as sms.portal.whatsapp.receive.message.fanout
    participant SQ as sms.portal.whatsapp.incoming.set-status.queue
    participant MC as MetaChannel
    participant MCFS as MetaChannelFileService
    actor EM as ExternalMetaService
    EM ->>+ MC: webhook for incoming message
    MC -)+ EM: getAttachmentFromUrl
    EM -->>- MC: attachment
    MC ->>+ MCFS: saveAttachment
    MCFS -->>- MC: URL
    MC -)- ME: publish
    ME -) S: handle
    S -) SQ: markMessageAsRead
    SQ -)+ MC: handle
    MC ->>- EM: setStatus

```
