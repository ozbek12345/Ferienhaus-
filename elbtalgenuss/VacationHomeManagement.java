package de.elbtalgenuss;


import de.elbtalgenuss.user.UserManagement;
import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@EnableSalespoint
public class VacationHomeManagement {
	private static final String LOGIN_ROUTE = "/login";

	/**
	 * The main application method
	 *
	 * @param args application arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(VacationHomeManagement.class, args);
	}

	@Configuration
	static class VacationhomeMaWebConfiguration implements WebMvcConfigurer {

		/**
		 * We configure {@code /login} to be directly routed to the {@code login} template without any controller
		 * interaction.
		 *
		 * @see org.springframework.web.servlet.config.annotation.WebMvcConfigurer#addViewControllers(org.springframework.web.servlet.config.annotation.ViewControllerRegistry)
		 */
		@Override
		public void addViewControllers(ViewControllerRegistry registry) {
			registry.addViewController(LOGIN_ROUTE).setViewName("login");
			registry.addViewController("/").setViewName("index");
		}
	}

	@Configuration
	static class WebSecurityConfiguration {

		private final UserManagement userManagement;

		public WebSecurityConfiguration(UserManagement userManagement) {
			this.userManagement = userManagement;
		}

		@Bean
		SecurityFilterChain VacationHomeSecurity(HttpSecurity http) throws Exception {
			return http
				.headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
				.csrf(AbstractHttpConfigurer::disable)

				.formLogin(login -> login
					.loginPage(LOGIN_ROUTE)
					.loginProcessingUrl(LOGIN_ROUTE)
					.successHandler((request, response, authentication) -> {

						String password = request.getParameter("password");
						String username = authentication.getName();

						// use UserManagement.authenticate authenticate locked users
						if (!userManagement.authenticate(username, password)) {

							request.getSession().invalidate();
							response.sendRedirect(LOGIN_ROUTE + "?error=locked");
							return;
						}

                        // login in with different roles
						if (authentication.getAuthorities().stream()
							.anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
							response.sendRedirect("/users");
						} else {
							response.sendRedirect("/");
						}
					})

				)
				.logout(logout -> logout
					.logoutUrl("/logout")
					.logoutSuccessUrl("/")
				)
				.build();
		}
	}

}