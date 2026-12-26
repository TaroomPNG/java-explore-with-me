package ru.practicum.stats.client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withCreatedEntity;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class StatsClientTest {
	private StatsClient statsClient;
	private MockRestServiceServer mockServer;

	@BeforeEach
	void setUp() {
		RestTemplate restTemplate = new RestTemplate();
		mockServer = MockRestServiceServer.createServer(restTemplate);
		statsClient = new StatsClient(restTemplate, "http://localhost:9090");
	}

	@Test
	void hitSendsPostRequest() {
		mockServer.expect(requestTo("http://localhost:9090/hit"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andRespond(withCreatedEntity(URI.create("http://localhost:9090/hit")));

		statsClient.hit(new EndpointHitDto(null, "ewm-main-service", "/events/1", "192.168.0.1",
				"2026-01-01 10:00:00"));

		mockServer.verify();
	}

	@Test
	void getStatsEncodesDatesAndReadsResponse() {
		mockServer.expect(requestTo("http://localhost:9090/stats?start=2026-01-01%2010:00:00"
						+ "&end=2026-01-01%2012:00:00&unique=true&uris=/events/1&uris=/events/2"))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withSuccess("[{\"app\":\"ewm-main-service\",\"uri\":\"/events/1\",\"hits\":3}]",
						MediaType.APPLICATION_JSON));

		List<ViewStatsDto> stats = statsClient.getStats(
				LocalDateTime.of(2026, 1, 1, 10, 0, 0),
				LocalDateTime.of(2026, 1, 1, 12, 0, 0),
				List.of("/events/1", "/events/2"),
				true);

		assertEquals(1, stats.size());
		assertEquals("ewm-main-service", stats.get(0).getApp());
		assertEquals("/events/1", stats.get(0).getUri());
		assertEquals(3L, stats.get(0).getHits());
		mockServer.verify();
	}
}
