package ru.practicum.stats.server.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.stats.dto.DateTimeFormat;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;
import ru.practicum.stats.server.model.Hit;
import ru.practicum.stats.server.repository.HitRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatsService {
	private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DateTimeFormat.PATTERN);

	private final HitRepository hitRepository;

	public StatsService(HitRepository hitRepository) {
		this.hitRepository = hitRepository;
	}

	@Transactional
	public void saveHit(EndpointHitDto hitDto) {
		Hit hit = new Hit();
		hit.setApp(hitDto.getApp());
		hit.setUri(hitDto.getUri());
		hit.setIp(hitDto.getIp());
		hit.setTimestamp(LocalDateTime.parse(hitDto.getTimestamp(), FORMATTER));
		hitRepository.save(hit);
	}

	public List<ViewStatsDto> getStats(LocalDateTime start, LocalDateTime end, List<String> uris, boolean unique) {
		boolean filterByUris = uris != null && !uris.isEmpty();
		if (unique) {
			return filterByUris
					? hitRepository.findUniqueStatsByUris(start, end, uris)
					: hitRepository.findUniqueStats(start, end);
		}
		return filterByUris
				? hitRepository.findStatsByUris(start, end, uris)
				: hitRepository.findStats(start, end);
	}
}
