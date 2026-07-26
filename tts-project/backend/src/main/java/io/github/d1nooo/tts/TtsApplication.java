package io.github.d1nooo.tts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.util.unit.DataSize;

import jakarta.servlet.MultipartConfigElement;

@SpringBootApplication
public class TtsApplication {

	public static void main(String[] args) {
		SpringApplication.run(TtsApplication.class, args);
	}

	@Bean
	public MultipartConfigElement multipartConfigElement() {
		MultipartConfigFactory factory = new MultipartConfigFactory();
		factory.setMaxFileSize(DataSize.ofMegabytes(10));
		factory.setMaxRequestSize(DataSize.ofMegabytes(10));
		return factory.createMultipartConfig();
	}

	@EventListener(ApplicationReadyEvent.class)
	public void checkConfiguration(ApplicationReadyEvent event) {
		Environment env = event.getApplicationContext().getEnvironment();
		String authToken = env.getProperty("tts.api.auth-token");

		if (authToken == null || authToken.trim().isEmpty()) {
			System.err.println("""

					================================================================================
					错误: 未配置 TTS API Auth Token
					================================================================================

					请通过以下方式之一配置 TTS_API_AUTH_TOKEN:

					1. Docker 部署:
					   docker-compose.yml 中设置环境变量:
					   environment:
					     - TTS_API_AUTH_TOKEN=your_token_here

					2. 命令行运行:
					   mvn spring-boot:run -DTTS_API_AUTH_TOKEN=your_token_here

					3. 环境变量:
					   Windows PowerShell:
					   $env:TTS_API_AUTH_TOKEN='your_token_here'; mvn spring-boot:run
					   Windows CMD:
					   set TTS_API_AUTH_TOKEN=your_token_here && mvn spring-boot:run
					   Linux/Mac:
					   export TTS_API_AUTH_TOKEN=your_token_here && mvn spring-boot:run

					4. IDEA 运行配置:
					   Run -> Edit Configurations -> Environment variables
					   添加: TTS_API_AUTH_TOKEN=your_token_here

					5. application.yml (不推荐，不要提交到版本控制):
					   tts:
					     api:
					       auth-token: your_token_here

					================================================================================
					应用将退出。请配置后重新启动。
					================================================================================

					""");

			System.exit(1);
		}
	}
}