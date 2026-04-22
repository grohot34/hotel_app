package ru.ris.hotelapp.application.service.oauth;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import ru.ris.hotelapp.security.EmailNormalization;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final GoogleOAuthUserProvisioningService provisioning;

    public CustomOAuth2UserService(GoogleOAuthUserProvisioningService provisioning) {
        this.provisioning = provisioning;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) {
        OAuth2User oauth2User = super.loadUser(userRequest);
        String email = oauth2User.getAttribute("email");
        String name = oauth2User.getAttribute("name");
        if (email == null || email.isBlank()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_user", "Email required from Google", null));
        }
        String normalized = EmailNormalization.normalize(email);
        String fullName = name != null && !name.isBlank() ? name : normalized;
        provisioning.ensureUserAndGuest(normalized, fullName);
        return oauth2User;
    }
}
