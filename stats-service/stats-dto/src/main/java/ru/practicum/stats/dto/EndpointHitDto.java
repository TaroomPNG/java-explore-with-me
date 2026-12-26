package ru.practicum.stats.dto;

public class EndpointHitDto {
	private Long id;
	private String app;
	private String uri;
	private String ip;
	private String timestamp;

	public EndpointHitDto() {
	}

	public EndpointHitDto(Long id, String app, String uri, String ip, String timestamp) {
		this.id = id;
		this.app = app;
		this.uri = uri;
		this.ip = ip;
		this.timestamp = timestamp;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getApp() {
		return app;
	}

	public void setApp(String app) {
		this.app = app;
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}
}
