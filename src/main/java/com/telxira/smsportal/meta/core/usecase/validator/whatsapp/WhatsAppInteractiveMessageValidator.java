package com.telxira.smsportal.meta.core.usecase.validator.whatsapp;

import com.telxira.smsportal.meta.core.model.ChannelType;
import com.telxira.smsportal.meta.core.model.message.MessageType;
import com.telxira.smsportal.meta.core.require.ChannelMessageValidator;
import com.telxira.smsportal.meta.expose.OutgoingMessageData;
import com.telxira.smsportal.meta.expose.typed.OutgoingInteractiveMessageDataPayload;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.*;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.Header;
import com.telxira.smsportal.meta.outbound.meta.whatsapp.interactive.model.header.HeaderType;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static com.telxira.smsportal.meta.core.require.ChannelMessageValidator.ValidationResult.invalid;

public class WhatsAppInteractiveMessageValidator implements ChannelMessageValidator {

    private static final int MAX_HEADER_TEXT_LENGTH = 60;
    private static final int MAX_FOOTER_TEXT_LENGTH = 60;
    private static final int MAX_BODY_TEXT_LENGTH = 1024;
    private static final int MAX_BUTTON_TITLE_TEXT_LENGTH = 20;
    private static final int MAX_BUTTON_ID_TEXT_LENGTH = 256;
    private static final int MAX_SECTION_TITLE_TEXT_LENGTH = 24;
    private static final int MAX_SECTION_ID_LENGTH = 200;
    private static final int MAX_SECTION_DESCRIPTION_LENGTH = 72;
    private static final int MAX_SECTION_ROWS_COUNT = 10;

    @Override
    public ChannelType channel() {
        return ChannelType.WHATSAPP;
    }

    @Override
    public MessageType messageType() {
        return MessageType.INTERACTIVE;
    }

    @Override
    public ValidationResult isValid(OutgoingMessageData message) {
        var interactiveMessage = (OutgoingInteractiveMessageDataPayload) message.getMessage();

        OutgoingInteractiveMessageDataPayload.Interactive interactive = interactiveMessage.getInteractive();

        if (interactive == null) {
            return invalid("Interactive object is required");
        }

        List<String> errors = new ArrayList<>();

        validateHeader(interactive.header(), errors);

        validateBody(interactive.body(), errors);

        validateFooter(interactive.footer(), errors);

        validateAction(interactive.action(), errors);

        return ValidationResult.invalid(errors);
    }

    public void validateAction(Action action, List<String> errors) {
        if (action == null) {
            errors.add("Action is required for interactive object");
            return;
        }

        if (action.buttonText() != null) {
            validateText(action.buttonText(), MAX_BUTTON_ID_TEXT_LENGTH, "Button text for action", errors);
        }

        if (action.buttons() != null) {
            validateActionButtons(action.buttons(), errors);
        }

        if (action.sections() != null) {
            for (Section section : action.sections()) {
                int indexOfSection = action.sections().indexOf(section);

                validateText(section.title(), MAX_SECTION_TITLE_TEXT_LENGTH, "sections[" + indexOfSection + "].title", errors);

                validateActionSectionRows(section.rows(), errors, indexOfSection);
            }
        }
    }

    public void validateActionSectionRows(List<Row> rows, List<String> errors, int indexOfSection) {
        if (rows.size() > MAX_SECTION_ROWS_COUNT) {
            errors.add("Limited to 10 rows across all sections");
        }

        for (Row row : rows) {
            int indexOfRow = rows.indexOf(row);

            String pathLocation = "sections[" + indexOfSection + "].row[" + indexOfRow + "].";

            validateText(row.title(), MAX_SECTION_TITLE_TEXT_LENGTH, pathLocation + "title", errors);

            validateText(row.id(), MAX_SECTION_ID_LENGTH, pathLocation + "id", errors);

            validateText(row.description(), MAX_SECTION_DESCRIPTION_LENGTH, pathLocation + "description", errors);
        }
    }

    public void validateActionButtons(List<Button> buttons, List<String> errors) {
        if (buttons.size() > 3) errors.add("Limited to 3 buttons in action");

        for (Button button : buttons) {
            int indexOfButton = buttons.indexOf(button);
            String buttonPath = "buttons[" + indexOfButton + "].";

            validateText(button.reply().title(), MAX_BUTTON_TITLE_TEXT_LENGTH, buttonPath + "title", errors);

            validateText(button.reply().id(), MAX_BUTTON_ID_TEXT_LENGTH, buttonPath + "id", errors);
        }
    }

    public void validateHeader(Header header, List<String> errors) {
        if (header == null) return;

        if (header.type() == HeaderType.DOCUMENT && header.document() == null) {
            errors.add("Document object is required for header type DOCUMENT");
        }

        if (header.type() == HeaderType.VIDEO && header.video() == null) {
            errors.add("Video object is required for header type VIDEO");
        }

        if (header.type() == HeaderType.TEXT) {
            validateText(header.text(), MAX_HEADER_TEXT_LENGTH, "Header text", errors);
        }
    }

    public void validateBody(Body body, List<String> errors) {
        if (body == null) {
            errors.add("Body object is required for interactive message");
            return;
        }

        validateText(body.text(), MAX_BODY_TEXT_LENGTH, "Interactive body text", errors);
    }

    public void validateFooter(Footer footer, List<String> errors) {
        if (footer == null) return;

        validateText(footer.text(), MAX_FOOTER_TEXT_LENGTH, "Footer text", errors);
    }

    private void validateText(CharSequence text, int maxLength, String fieldName, List<String> errors) {
        if (StringUtils.isBlank(text)) {
            errors.add(fieldName + " is required");
            return;
        }

        if (text.length() > maxLength) {
            errors.add("%s is too large. Maximum length: %s characters. Current length: %s"
                    .formatted(fieldName, maxLength, text.length()));
        }
    }

}
