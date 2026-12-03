package vn.rikkei.jobmatch.ai;

public class BadLlmOutputException extends RuntimeException {
    public BadLlmOutputException() {
        super("Nội dung LLM không đúng định dạng");
    }
}
