package com.telxira.smsportal.meta.outbound.meta;

import com.telxira.smsportal.meta.core.model.MetaDestination;
import com.telxira.smsportal.meta.core.model.MetaPhoneNumber;
import com.telxira.smsportal.meta.core.model.MetaTarget;
import com.telxira.smsportal.meta.core.model.message.MetaMessage;
import com.telxira.smsportal.meta.core.model.message.typed.*;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.*;

import java.util.UUID;

import static java.util.UUID.randomUUID;

public class TestDataProvider {

    public static final OutgoingMessageData TEST_VALID_TEXT_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(TextMessageDataPayload.builder().build())
            .build();//new OutgoingMessageData(randomUUID(), randomUUID(), "48999999999", null, );
    public static final OutgoingMessageData TEST_VALID_IMAGE_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(ImageMessageDataPayload.builder().build())
            .build();//new OutgoingMessageData(randomUUID(), randomUUID(), "48999999999", null, );
    public static final OutgoingMessageData TEST_VALID_VIDEO_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(VideoMessageDataPayload.builder().build())
            .build();//new OutgoingMessageData(randomUUID(), randomUUID(), "48999999999", null, );
    public static final OutgoingMessageData TEST_VALID_DOCUMENT_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(DocumentMessageDataPayload.builder().build())
            .build();//new OutgoingMessageData(randomUUID(), randomUUID(), "48999999999", null, );
    public static final OutgoingMessageData TEST_VALID_LOCATION_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(LocationMessageDataPayload.builder().build())
            .build();//new OutgoingMessageData(randomUUID(), randomUUID(), "48999999999", null, );
    public static final OutgoingMessageData TEST_INVALID_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(TextMessageDataPayload.builder().build())
            .build();//new OutgoingMessageData(randomUUID(), randomUUID(), "48999999999", null, );
    public static final OutgoingMessageData TEST_INVALID_NEW_MESSAGE_WITH_TRACKING_DATA = OutgoingMessageData.builder()
            .trackingData("tracking data test")
            .message(TextMessageDataPayload.builder().build())
            .build();//new OutgoingMessageData(randomUUID(), randomUUID(), "48999999999", null, );
    public static final OutgoingMessageData TEST_VALID_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_BLACK_LIST = OutgoingMessageData.builder()
            .phoneNumberId(UUID.fromString("10000000-0000-0000-0000-000000000000"))
            .destination("48999999999")
            .message(TextMessageDataPayload.builder().build())
            .build();
    public static final OutgoingMessageData TEST_VALID_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_WHITE_LIST = OutgoingMessageData.builder()
            .phoneNumberId(UUID.fromString("20000000-0000-0000-0000-000000000000"))
            .destination("48999999999")
            .message(TextMessageDataPayload.builder().build())
            .build();
    public static final OutgoingMessageData TEST_VALID_TEXT_INPUT_MESSAGE_WITH_ACCOUNT_WITHOUT_FILTERING_LIST_MODE = OutgoingMessageData.builder()
            .phoneNumberId(UUID.fromString("30000000-0000-0000-0000-000000000000"))
            .message(TextMessageDataPayload.builder().build())
            .build();
    public static final OutgoingMessageData TEST_VALID_BUTTON_INTERACTIVE_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(OutgoingInteractiveMessageDataPayload.builder().build())
            .build();

    public static final OutgoingMessageData TEST_VALID_LIST_INTERACTIVE_NEW_MESSAGE = OutgoingMessageData.builder()
            .message(OutgoingInteractiveMessageDataPayload.builder().build())
            .build();

    public static final MetaMessage TEST_TEXT_INPUT_MESSAGE = new MetaTextMessage("Test message")
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber().externalId(randomUUID()))
                    .metaDestination(new MetaDestination().destination("48999999999")));

    public static final MetaMessage TEST_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_BLACK_LIST = new MetaTextMessage("Test message")
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber()
                            .externalId(UUID.fromString("10000000-0000-0000-0000-000000000000")))
                    .metaDestination(new MetaDestination().destination("48999999999")));

    public static final MetaMessage TEST_TEXT_INPUT_MESSAGE_WITH_NUMBER_ON_WHITE_LIST = new MetaTextMessage("Test message")
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber()
                            .externalId(UUID.fromString("20000000-0000-0000-0000-000000000000")))
                    .metaDestination(new MetaDestination().destination("48999999999")));

    public static final MetaMessage TEST_TEXT_INPUT_MESSAGE_WITH_ACCOUNT_WITHOUT_FILTERING_LIST = new MetaTextMessage("Test message")
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber()
                            .externalId(UUID.fromString("30000000-0000-0000-0000-000000000000")))
                    .metaDestination(new MetaDestination().destination("48999999999")));

    public static final MetaMessage TEST_IMAGE_INPUT_MESSAGE = MetaImageMessage.builder()
            .link("http://test.com/img.jpg").build()
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber().externalId(randomUUID()))
                    .metaDestination(new MetaDestination().destination("48999999999")));

    public static final MetaMessage TEST_VIDEO_INPUT_MESSAGE = MetaVideoMessage.builder()
            .link("http://test.com/video.mp4").build()
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber().externalId(randomUUID()))
                    .metaDestination(new MetaDestination().destination("48999999999")));


    public static final MetaMessage TEST_DOCUMENT_INPUT_MESSAGE = MetaDocumentMessage.builder()
            .link("http://test.com/document.pdf")
            .filename("fileName").build()
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber().externalId(randomUUID()))
                    .metaDestination(new MetaDestination().destination("48999999999")));

    public static final MetaMessage TEST_LOCATION_INPUT_MESSAGE = MetaLocationMessage.builder()
            .latitude("1")
            .longitude("2")
            .address("test address").build()
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber().externalId(randomUUID()))
                    .metaDestination(new MetaDestination().destination("48999999999")));
    public static final MetaMessage TEST_INTERACTIVE_BUTTON_INPUT_MESSAGE = MetaInteractiveMessage.builder()
            .jsonContent("""
                    {
                       "body":{
                          "text":"BUTTON_TEXT"
                       },
                       "type":"BUTTON",
                       "action":{
                          "button":null,
                          "buttons":[
                             {
                                "type":"REPLY",
                                "reply":{
                                   "id":"UNIQUE_BUTTON_ID_1",
                                   "title":"BUTTON_TITLE_1"
                                }
                             }
                          ],
                          "sections":null,
                          "catalog_id":null,
                          "product_retailer_id":null
                       },
                       "footer":null,
                       "header":{
                          "text":null,
                          "type":"IMAGE",
                          "image":{
                             "id":"",
                             "link":"https://upload.wikimedia.org/wikipedia/commons/8/87/Tamarama_Beach.jpg"
                          },
                          "video":null,
                          "document":null
                       }
                    }
                    """)
            .build()
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber().externalId(randomUUID()))
                    .metaDestination(new MetaDestination().destination("48999999999")));
    public static final MetaMessage TEST_INTERACTIVE_LIST_INPUT_MESSAGE = MetaInteractiveMessage.builder()
            .jsonContent("""
                    {
                        "action": {
                            "button": "cta-button-content",
                            "buttons": null,
                            "catalog_id": null,
                            "product_retailer_id": null,
                            "sections": [
                                {
                                    "product_items": null,
                                    "rows": [
                                        {
                                            "description": "1",
                                            "id": "1",
                                            "title": "1"
                                        }
                                    ],
                                    "title": ""
                                }
                            ]
                        },
                        "body": {
                            "text": "BUTTON_TEXT"
                        },
                        "footer": null,
                        "header": {
                            "document": null,
                            "image": null,
                            "text": "your-header-content",
                            "type": "TEXT",
                            "video": null
                        },
                        "type": "LIST"
                    }
                    """)
            .build()
            .target(new MetaTarget()
                    .phoneNumber(new MetaPhoneNumber().externalId(randomUUID()))
                    .metaDestination(new MetaDestination().destination("48999999999")));

}
