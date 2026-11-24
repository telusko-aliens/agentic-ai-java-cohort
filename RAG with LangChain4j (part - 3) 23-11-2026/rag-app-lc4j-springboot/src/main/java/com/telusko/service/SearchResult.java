package com.telusko.service;

public record SearchResult(
		String text,
		double score,
		String source
		) {

}
