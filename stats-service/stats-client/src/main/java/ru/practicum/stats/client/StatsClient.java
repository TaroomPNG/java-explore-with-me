package ru.practicum.stats.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import ru.practicum.stats.dto.DateTimeFormat;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

public class StatsClient {
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DateTimeFormat.PATTERN);

	private final RestTemplate restTemplate;
	private final String serverUrl;

	public StatsClient(RestTemplate restTemplate, String serverUrl) {
		this.restTemplate = restTemplate;
		this.serverUrl = serverUrl;
	}

	public void hit(EndpointHitDto hitDto) {
		restTemplate.postForEntity(serverUrl + "/hit", hitDto, Void.class);
	}

	public List<ViewStatsDto> getStats(LocalDateTime start, LocalDateTime end, List<String> uris, boolean unique) {
		UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(serverUrl + "/stats")
				.queryParam("start", start.format(FORMATTER))
				.queryParam("end", end.format(FORMATTER))
				.queryParam("unique", unique);
		if (uris != null) {
			for (String uri : uris) {
				builder.queryParam("uris", uri);
			}
		}
		URI uri = builder.encode().build().toUri();
		ResponseEntity<List<ViewStatsDto>> response = restTemplate.exchange(
				uri,
				HttpMethod.GET,
				HttpEntity.EMPTY,
				new ParameterizedTypeReference<>() {
				});
		List<ViewStatsDto> body = response.getBody();
		return body != null ? body : Collections.emptyList();
	}
}
