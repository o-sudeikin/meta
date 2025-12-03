package com.telxira.smsportal.meta.core.usecase.validator;

import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.core.usecase.validator.whatsapp.WhatsAppInteractiveMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.OutgoingInteractiveMessageDataPayload;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.HeaderType;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types.HeaderTypeDocument;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.types.HeaderTypeVideo;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WhatsAppInteractiveMessageValidatorTest {

    private final WhatsAppInteractiveMessageValidator validator = new WhatsAppInteractiveMessageValidator();

    @Test
    void shouldRejectInteractiveMessageWithNullInteractive() {
        OutgoingInteractiveMessageDataPayload message = new OutgoingInteractiveMessageDataPayload();

        ChannelMessageValidator.ValidationResult result = validator.isValid(OutgoingMessageData.builder().message(message).build());

        assertEquals(ChannelMessageValidator.ValidationResult.invalid(List.of("Interactive object is required")), result);
    }

    //#region Header

    //#region text-header
    @Test
    void shouldAcceptTextHeader() {
        Header header = Header.builder()
                .type(HeaderType.TEXT)
                .text("example text")
                .build();

        assertDoesNotThrow(() -> validator.validateHeader(header, List.of()));
    }

    @Test
    void shouldRejectTextHeader() {
        List<String> errors = new ArrayList<>();

        Header header = Header.builder()
                .type(HeaderType.TEXT)
                .text(null)
                .build();

        validator.validateHeader(header, errors);

        assertEquals(List.of("Header text is required"), errors);
    }
    //#endregion text-header

    //#region video-header
    @Test
    void shouldAcceptVideoHeader() {
        Header header = Header.builder()
                .type(HeaderType.VIDEO)
                .video(new HeaderTypeVideo())
                .build();

        assertDoesNotThrow(() -> validator.validateHeader(header, List.of()));
    }

    @Test
    void shouldRejectVideoHeaderWithNullVideo() {
        List<String> errors = new ArrayList<>();

        Header header = Header.builder()
                .type(HeaderType.VIDEO)
                .video(null)
                .build();

        validator.validateHeader(header, errors);

        assertEquals(List.of("Video object is required for header type VIDEO"), errors);
    }
    //#endregion video-header

    //#region document-header
    @Test
    void shouldAcceptDocumentHeader() {
        Header header = Header.builder()
                .type(HeaderType.DOCUMENT)
                .document(new HeaderTypeDocument())
                .build();

        assertDoesNotThrow(() -> validator.validateHeader(header, List.of()));
    }

    @Test
    void shouldRejectDocumentHeaderWithNullDocument() {
        List<String> errors = new ArrayList<>();

        Header header = Header.builder()
                .type(HeaderType.DOCUMENT)
                .document(null)
                .build();

        validator.validateHeader(header, errors);

        assertEquals(List.of("Document object is required for header type DOCUMENT"), errors);
    }

    //#endregion document-header

    //#endregion Header

    //#region Body
    @Test
    void shouldAcceptBody() {
        Body body = new Body("text");

        assertDoesNotThrow(() -> validator.validateBody(body, List.of()));
    }

    @Test
    void shouldRejectBodyWithNullText() {
        List<String> errors = new ArrayList<>();

        Body body = new Body(null);

        validator.validateBody(body, errors);

        assertEquals(List.of("Interactive body text is required"), errors);
    }

    @Test
    void shouldRejectBodyWithTooLongText() {
        List<String> errors = new ArrayList<>();

        Body body = new Body("test".repeat(10_000));

        validator.validateBody(body, errors);

        assertEquals(List.of("Interactive body text is too large. Maximum length: 1024 characters. Current length: 40000"), errors);
    }
    //#endregion Body

    //#region Footer
    @Test
    void shouldAcceptFooter() {
        assertDoesNotThrow(() -> validator.validateFooter(new Footer("text"), List.of()));
    }

    @Test
    void shouldRejectFooterWithNullText() {
        List<String> errors = new ArrayList<>();

        validator.validateFooter(new Footer(null), errors);

        assertEquals(List.of("Footer text is required"), errors);
    }

    @Test
    void shouldRejectFooterWithTooLongText() {
        List<String> errors = new ArrayList<>();

        validator.validateFooter(new Footer("test".repeat(10_000)), errors);

        assertEquals(List.of("Footer text is too large. Maximum length: 60 characters. Current length: 40000"), errors);
    }
    //#endregion Footer

    //#region Action
    @Test
    void shouldAcceptAction() {
        Action action = Action.builder()
                .buttonText("example button text")
                .buttons(List.of(new Button(ButtonType.REPLY, new Reply("id", "title"))))
                .sections(List.of(new Section("title", List.of(), List.of())))
                .build();

        assertDoesNotThrow(() -> validator.validateAction(action, List.of()));
    }

    @Test
    void shouldRejectActionWithNullAction() {
        List<String> errors = new ArrayList<>();

        validator.validateAction(null, errors);

        assertEquals(List.of("Action is required for interactive object"), errors);
    }

    //#region action-button
    @Test
    void shouldRejectActionWithTooLongButtonText() {
        List<String> errors = new ArrayList<>();

        Action action = Action.builder()
                .buttonText("example button text".repeat(10_000))
                .build();

        validator.validateAction(action, errors);

        assertEquals(List.of("Button text for action is too large. Maximum length: 256 characters. Current length: 190000"), errors);
    }

    @Test
    void shouldRejectActionWithTooManyButtons() {
        List<String> errors = new ArrayList<>();

        List<Button> buttons = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            buttons.add(new Button(ButtonType.REPLY, new Reply("id", "title")));
        }

        Action action = Action.builder().buttons(buttons).build();

        validator.validateAction(action, errors);

        assertEquals(List.of("Limited to 3 buttons in action"), errors);
    }

    @Test
    void shouldRejectActionWithInvalidButtonArguments() {
        List<String> errors = new ArrayList<>();

        Action action = Action.builder()
                .buttons(List.of(new Button(ButtonType.REPLY, new Reply("id".repeat(10_000), "title".repeat(10_000)))))
                .build();

        validator.validateAction(action, errors);

        assertEquals(
                List.of(
                        "buttons[0].title is too large. Maximum length: 20 characters. Current length: 50000",
                        "buttons[0].id is too large. Maximum length: 256 characters. Current length: 20000"
                ), errors);
    }
    //#endregion action-button

    @Test
    void shouldRejectActionWithInvalidSectionArguments() {
        List<String> errors = new ArrayList<>();

        Row row = new Row("id".repeat(10_00), "title".repeat(10_00), "description".repeat(10_00));

        Action action = Action.builder()
                .sections(List.of(new Section("title".repeat(10_00), List.of(), List.of(row))))
                .build();

        validator.validateAction(action, errors);

        assertEquals(
                List.of(
                        "sections[0].title is too large. Maximum length: 24 characters. Current length: 5000",
                        "sections[0].row[0].title is too large. Maximum length: 24 characters. Current length: 5000",
                        "sections[0].row[0].id is too large. Maximum length: 200 characters. Current length: 2000",
                        "sections[0].row[0].description is too large. Maximum length: 72 characters. Current length: 11000"
                ), errors);
    }

    //#endregion Action

}
