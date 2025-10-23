package com.williansmacena.demo_restclient_springboot;

import java.util.List;
import java.util.Map;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonProperty;

@SpringBootApplication
public class DemoRestclientSpringbootApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoRestclientSpringbootApplication.class, args);
    }

    @Bean
    ApplicationRunner runner(CrudService crudService) {
        return args -> {
            var user1 = new User("Willians Macena", 44321, "Brazil");
            var user2 = new User("Celestino Souza Barros", 44324, "Uruguay");
            // create users and print the generated _id returned by the API
            String id1 = crudService.CreateUserAndGetId(user1);
            String id2 = crudService.CreateUserAndGetId(user2);
            System.out.println("Created user1 id: " + id1);
            System.out.println("Created user2 id: " + id2);
            System.out.println("Users created");
            System.out.println("###################");
			System.out.println(crudService.getUser(id1));
			System.out.println(crudService.getUser(id2));
            System.out.println("Get");
            System.out.println("###################");
			user1 = user1.setUser("Willians dos Santos Macena", 44332, "EUA");
			crudService.updateUser(id1, user1);
            System.out.println("User updated");
            System.out.println("###################");
			crudService.deleteUser(id2);
            System.out.println("User 2 deleted");
            System.out.println("List users:");
			System.out.println(crudService.listUsers());
            System.out.println("###################");
            System.out.println("###################");
        };
    }

    @Bean
    RestClient crudClient() {
        return RestClient.create("https://crudcrud.com/api/1ac3c1a6b5a141b5b04c3a924971c8d2");
    }
}

@Service
class CrudService {
	@JsonProperty("_id")
	private String id;
    private final RestClient restClient;

	public String getId() {
		return id;
	}

    public CrudService(RestClient restClient) {
        this.restClient = restClient;
    }

    public User CreateUser(User user) {
        return restClient.post()
                .uri("/users")
                .body(user)
                .retrieve()
                .body(User.class);
    }

    public String CreateUserAndGetId(User user) {
        Map<String, Object> resp = restClient.post()
                .uri("/users")
                .body(user)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        Object id = resp != null ? resp.get("_id") : null;

        return id != null ? id.toString() : null;
    }

    public User getUser(String id) {
        return restClient.get().uri("/users/{id}", id).retrieve().body(User.class);
    }

	public void updateUser(String id, User user){
		restClient.put().uri("/users/{id}", id).body(user).retrieve().toBodilessEntity();
	}

	public void deleteUser(String id){
		restClient.delete().uri("/users/{id}", id).retrieve().toBodilessEntity();
	}

	public List<User> listUsers(){
		return restClient.get().uri("/users").retrieve().body(new ParameterizedTypeReference<List<User>>(){});
	}

}

record User(String name, int postalCode, String country) {
	public User setUser(String name, int postalCode, String country){
		return new User(name, postalCode,country);
	}
}
