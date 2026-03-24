package ch.usi.inf.bsc.sa4.blockhop.controller.dto;

public record AttemptProgressUpdateDto(
        String progressType,
        int amount
) {
}