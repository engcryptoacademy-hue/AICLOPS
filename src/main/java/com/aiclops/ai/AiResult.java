package com.aiclops.ai;

/**
 * Text returned by an AI provider.
 *
 * @param text      the explanation (empty if refused)
 * @param provider  provider name
 * @param model     model that produced the answer
 * @param refused   true if the provider declined to answer
 * @param truncated true if the answer was cut off by the token limit
 */
public record AiResult(String text, String provider, String model, boolean refused, boolean truncated) {
}
