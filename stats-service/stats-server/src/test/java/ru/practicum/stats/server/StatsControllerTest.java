package ru.practicum.stats.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;
import ru.practicum.stats.server.controller.StatsController;
import ru.practicum.stats.server.model.Hit;
import ru.practicum.stats.server.repository.HitRepository;
import ru.practicum.stats.server.service.StatsService;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class StatsControllerTest {
	@Mock
	private HitRepository hitRepository;

	private MockMvc mockMvc;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp() {
		StatsService statsService = new StatsService(hitRepository);
		mockMvc = MockMvcBuilders.standaloneSetup(new StatsController(statsService)).build();
	}

	@Test
	void saveHitReturnsCreated() throws Exception {
		EndpointHitDto hitDto = new EndpointHitDto(null, "ewm-main-service", "/events/1", "192.168.0.1",
				"2026-01-01 10:00:00");
		when(hitRepository.save(any(Hit.class))).thenAnswer(invocation -> invocation.getArgument(0));

		mockMvc.perform(post("/hit")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(hitDto)))
				.andExpect(status().isCreated());

		verify(hitRepository).save(any(Hit.class));
	}

	@Test
	void getStatsWithoutUrisReturnsServiceResult() throws Exception {
		LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 59, 59);
		when(hitRepository.findStats(start, end)).thenReturn(List.of(
				new ViewStatsDto("ewm-main-service", "/events/1", 2L),
				new ViewStatsDto("ewm-main-service", "/events/2", 1L)));

		mockMvc.perform(get("/stats")
						.param("start", "2026-01-01 00:00:00")
						.param("end", "2026-01-01 23:59:59"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[0].uri").value("/events/1"))
				.andExpect(jsonPath("$[0].hits").value(2))
				.andExpect(jsonPath("$[1].uri").value("/events/2"))
				.andExpect(jsonPath("$[1].hits").value(1));
	}

	@Test
	void getStatsPassesUriFilterAndUniqueFlag() throws Exception {
		LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 59, 59);
		when(hitRepository.findUniqueStatsByUris(start, end, List.of("/events/1")))
				.thenReturn(List.of(new ViewStatsDto("ewm-main-service", "/events/1", 2L)));

		mockMvc.perform(get("/stats")
						.param("start", "2026-01-01 00:00:00")
						.param("end", "2026-01-01 23:59:59")
						.param("uris", "/events/1")
						.param("unique", "true"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].hits").value(2));
	}

	@Test
	void getStatsPassesSeveralUris() throws Exception {
		LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 1, 1, 23, 59, 59);
		when(hitRepository.findStatsByUris(start, end, List.of("/events/1", "/events/2")))
				.thenReturn(List.of(
						new ViewStatsDto("ewm-main-service", "/events/1", 1L),
						new ViewStatsDto("ewm-main-service", "/events/2", 1L)));

		mockMvc.perform(get("/stats")
						.param("start", "2026-01-01 00:00:00")
						.param("end", "2026-01-01 23:59:59")
						.param("uris", "/events/1", "/events/2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));
	}

	@Test
	void getStatsReturnsEmptyListFromService() throws Exception {
		LocalDateTime start = LocalDateTime.of(2026, 2, 1, 0, 0, 0);
		LocalDateTime end = LocalDateTime.of(2026, 2, 1, 23, 59, 59);
		when(hitRepository.findStats(start, end)).thenReturn(List.of());

		mockMvc.perform(get("/stats")
						.param("start", "2026-02-01 00:00:00")
						.param("end", "2026-02-01 23:59:59"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void getStatsRejectsInvalidDateFormat() throws Exception {
		mockMvc.perform(get("/stats")
						.param("start", "01-01-2026 00:00:00")
						.param("end", "2026-01-01 23:59:59"))
				.andExpect(status().isBadRequest());
	}
}
