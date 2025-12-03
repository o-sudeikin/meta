package com.telxira.smsportal.meta.outbound.meta.whatsapp.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Data
@Builder
@AllArgsConstructor
public class BusinessProfileRequest {
    @NotEmpty(message = "About text cannot be empty.")
    @Size(min = 1, max = 139, message = "About text must be between 1 and 139 characters.")
    private String about;

    @Size(max = 256, message = "Address must not exceed 256 characters.")
    private String address;

    @Size(max = 512, message = "Description must not exceed 512 characters.")
    private String description;

    @Email(message = "Email must be in valid format.")
    @Size(max = 128, message = "Email must not exceed 128 characters.")
    private String email;

    @NotEmpty(message = "Messaging product is required.")
    @JsonProperty("messaging_product")
    private String messagingProduct;
    @JsonProperty("profile_picture_handle")
    private String profilePictureHandle;
    @Enumerated
    private VerticalEnum vertical;

    @Size(max = 2, message = "There is a maximum of 2 websites.")
    private List<@Size(max = 256, message = "Website URL must not exceed 256 characters.") String> websites;

}
