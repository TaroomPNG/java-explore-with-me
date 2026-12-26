package ru.practicum.stats.server.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;
import ru.practicum.stats.server.model.Hit;
import ru.practicum.stats.server.repository.HitRepository;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {
	@Mock
	private HitRepository hitRepository;

	private StatsService statsService;

	@BeforeEach
	void setUp() {
		statsService = new StatsService(hitRepository);
	}

	@Test
	void saveHitParsesTimestampAndStoresHit() {
		EndpointHitDto hitDto = new EndpointHitDto(null, "ewm-main-service", "/events/1", "192.168.0.1",
				"2026-01-01 10:00:00");
		when(hitRepository.save(any(Hit.class))).thenAnswer(invocation -> invocation.getArgument(0));

		statsService.saveHit(hitDto);

		ArgumentCaptor<Hit> captor = ArgumentCaptor.forClass(Hit.class);
		verify(hitRepository).save(captor.capture());
		Hit saved = captor.getValue();
		assertEquals("ewm-main-service", saved.getApp());
		assertEquals("/events/1", saved.getUri());
		assertEquals("192.168.0.1", saved.getIp());
		assertEquals(LocalDateTime.of(2026, 1, 1, 10, 0, 0), saved.getTimestamp());
	}

	@Test
	void getStatsWithoutUrisUsesFindStats() {
		LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 59, 59);
		List<ViewStatsDto> expected = List.of(new ViewStatsDto("ewm-main-service", "/events/1", 2L));
		when(hitRepository.findStats(start, end)).thenReturn(expected);

		List<ViewStatsDto> actual = statsService.getStats(start, end, null, false);

		assertEquals(1, actual.size());
		assertEquals("/events/1", actual.get(0).getUri());
		assertEquals(2L, actual.get(0).getHits());
		verify(hitRepository).findStats(start, end);
	}

	@Test
	void getStatsWithUrisUsesFindStatsByUris() {
		LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 59, 59);
		List<String> uris = List.of("/events/1", "/events/2");
		List<ViewStatsDto> expected = List.of(new ViewStatsDto("ewm-main-service", "/events/1", 1L));
		when(hitRepository.findStatsByUris(start, end, uris)).thenReturn(expected);

		List<ViewStatsDto> actual = statsService.getStats(start, end, uris, false);

		assertEquals(1, actual.size());
		assertEquals("/events/1", actual.get(0).getUri());
		verify(hitRepository).findStatsByUris(start, end, uris);
	}

	@Test
	void getStatsUniqueWithoutUrisUsesFindUniqueStats() {
		LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 59, 59);
		List<ViewStatsDto> expected = List.of(new ViewStatsDto("ewm-main-service", "/events/1", 1L));
		when(hitRepository.findUniqueStats(start, end)).thenReturn(expected);

		List<ViewStatsDto> actual = statsService.getStats(start, end, List.of(), true);

		assertEquals(1, actual.size());
		assertEquals(1L, actual.get(0).getHits());
		verify(hitRepository).findUniqueStats(start, end);
	}

	@Test
	void getStatsUniqueWithUrisUsesFindUniqueStatsByUris() {
		LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 59, 59);
		List<String> uris = List.of("/events/1");
		List<ViewStatsDto> expected = List.of(new ViewStatsDto("ewm-main-service", "/events/1", 2L));
		when(hitRepository.findUniqueStatsByUris(start, end, uris)).thenReturn(expected);

		List<ViewStatsDto> actual = statsService.getStats(start, end, uris, true);

		assertEquals(1, actual.size());
		assertEquals(2L, actual.get(0).getHits());
		verify(hitRepository).findUniqueStatsByUris(start, end, uris);
	}
}
