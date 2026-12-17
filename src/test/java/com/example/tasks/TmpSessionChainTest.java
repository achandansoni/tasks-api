package com.example.tasks;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.tasks.auth.SecurityBeans;
import com.example.tasks.controller.AuthController;
import com.example.tasks.controller.TaskController;
import com.example.tasks.service.AuthService;
import com.example.tasks.service.TaskService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

// TEMPORARY verification of step 4d. Deleted after it runs.
@WebMvcTest(controllers = { TaskController.class, AuthController.class })
@Import(SecurityBeans.class)
class TmpSessionChainTest {

    @Autowired
    MockMvc mvc;
    @MockitoBean
    TaskService taskService;
    @MockitoBean
    AuthService authService;
    @MockitoBean
    UserDetailsService userDetailsService;

    @Test
    void sessionPathWithoutLoginIs401() throws Exception {
        mvc.perform(get("/api/session/tasks")).andExpect(status().isUnauthorized());
    }

    @Test
    void otherPathsStayOpen() throws Exception {
        mvc.perform(post("/api/auth/logout")).andExpect(status().isNoContent());
    }

    @Test
    void loginThenAccessThenLogoutThenDenied() throws Exception {
        when(authService.authenticate(any())).thenReturn(UsernamePasswordAuthenticationToken
                .authenticated("asha@x.com", null, List.of(new SimpleGrantedAuthority("ROLE_USER"))));

        MvcResult login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"asha@x.com\",\"password\":\"correct-horse-9\"}"))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session, "login must create a session");

        mvc.perform(get("/api/session/tasks").session(session)).andExpect(status().isOk());
        mvc.perform(post("/api/auth/logout").session(session)).andExpect(status().isNoContent());
        mvc.perform(get("/api/session/tasks").session(session)).andExpect(status().isUnauthorized());
    }
}
