package backend.academy.linktracker.scrapper.resilient;

import backend.academy.linktracker.scrapper.filters.RateLimitingFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.PrintWriter;
import java.io.StringWriter;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.ReflectionTestUtils.setField;

class RateLimitingFilterTest {

    private RateLimitingFilter filter;

    @BeforeEach
    void setUp() {
        filter = new RateLimitingFilter();
        setField(filter, "capacity", 1);
        setField(filter, "refillIntervalSeconds", 60);
    }

    @Test
    void shouldAllowFirstRequest() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getRemoteAddr()).thenReturn("ip-1");

        filter.doFilter(req, resp, chain);

        verify(chain, times(1)).doFilter(req, resp);
        verify(resp, never()).setStatus(429);
    }

    @Test
    void shouldBlockSecondRequest() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getRemoteAddr()).thenReturn("ip-2");

        StringWriter writer = new StringWriter();
        PrintWriter pw = new PrintWriter(writer);
        when(resp.getWriter()).thenReturn(pw);

        filter.doFilter(req, resp, chain);
        filter.doFilter(req, resp, chain);
        verify(resp).setStatus(429);
        verify(chain, times(1)).doFilter(req, resp);
        assertTrue(writer.toString().contains("Too many requests"));
    }
}
