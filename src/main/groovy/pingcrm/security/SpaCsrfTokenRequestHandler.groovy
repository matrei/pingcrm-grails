/*
 * Copyright 2026-present original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package pingcrm.security

import java.util.function.Supplier

import groovy.transform.CompileStatic

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

import org.springframework.security.web.csrf.CsrfToken
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler
import org.springframework.security.web.csrf.CsrfTokenRequestHandler
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler
import org.springframework.security.web.util.matcher.RequestMatcher

/**
 * Handles the CSRF token of a single-page application as Spring Security's csrf.spa() does:
 * the token is loaded on every request, which sets the XSRF-TOKEN cookie, and accepted as
 * it is in the X-XSRF-TOKEN header (sent by Inertia). But the cookie isn't set on the
 * responses that are cached, e.g. the static files, as it would be cached with them.
 *
 * @author Mattias Reichel
 * @since 5.0.1
 */
@CompileStatic
class SpaCsrfTokenRequestHandler implements CsrfTokenRequestHandler {

    private final CsrfTokenRequestAttributeHandler plain = new CsrfTokenRequestAttributeHandler()

    /**
     * Loads the token on every request, which sets the cookie,
     * as it has no attribute name to put the token in until it's loaded
     */
    private final CsrfTokenRequestAttributeHandler loading = new XorCsrfTokenRequestAttributeHandler(csrfRequestAttributeName: null)

    /** Only loads the token if something uses it */
    private final CsrfTokenRequestAttributeHandler deferring = new XorCsrfTokenRequestAttributeHandler()

    private final RequestMatcher cachedResponses

    /**
     * @param cachedResponses The requests whose responses are cached
     */
    SpaCsrfTokenRequestHandler(RequestMatcher cachedResponses) {
        this.cachedResponses = cachedResponses
    }

    @Override
    void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> csrfToken) {
        (cachedResponses.matches(request) ? deferring : loading).handle(request, response, csrfToken)
    }

    @Override
    String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        var handler = request.getHeader(csrfToken.headerName) ? plain : loading
        handler.resolveCsrfTokenValue(request, csrfToken)
    }
}
