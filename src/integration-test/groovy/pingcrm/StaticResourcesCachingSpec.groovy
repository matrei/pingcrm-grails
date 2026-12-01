package pingcrm

import spock.lang.Specification

import grails.testing.mixin.integration.Integration
import org.apache.grails.testing.http.client.HttpClientSupport

@Integration
class StaticResourcesCachingSpec extends Specification implements HttpClientSupport {

    void 'bundled javascript and css are cached for one year'() {

        when: 'requesting a bundled resource'
            var response = http("/static/dist/js/$resourceFile")

        then: 'the cache header is correct'
            response.assertHeaders(200,
                'Cache-Control': 'max-age=31536000, public'
            )

        and: 'no cookie is set, as it would be cached with the resource'
            !response.headers().firstValue('Set-Cookie').present

        where:
            resourceFile << [
                'test.js',
                'test.css'
            ]
    }

    void 'favicon is cached for one hour'() {

        when: 'requesting the favicon'
            var response = http('/static/favicon.svg')

        then: 'the cache header is correct'
            response.assertHeaders(200,
                'Cache-Control': 'max-age=3600, public'
            )

        and: 'no cookie is set, as it would be cached with the favicon'
            !response.headers().firstValue('Set-Cookie').present
    }

}
