package com.hyperlocal.bookings;

import com.hyperlocal.bookings.model.ServiceCategory;
import com.hyperlocal.bookings.repository.ServiceCategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.Arrays;
import java.util.List;

@SpringBootApplication
@EnableDiscoveryClient
public class BookingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookingServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner loadCategories(ServiceCategoryRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                List<ServiceCategory> categories = Arrays.asList(
                    ServiceCategory.builder()
                        .name("Electrical Repair")
                        .description("Professional electrical services for switchboards, wiring, lighting, and short circuits.")
                        .imageUrl("Zap")
                        .basePrice(200.0)
                        .build(),
                    ServiceCategory.builder()
                        .name("Plumbing")
                        .description("Leakages, tap installs, blockages, and general pipe fittings by certified plumbers.")
                        .imageUrl("Droplet")
                        .basePrice(150.0)
                        .build(),
                    ServiceCategory.builder()
                        .name("House Cleaning")
                        .description("Deep home cleaning, kitchen cleaning, bathroom cleaning, and dusting services.")
                        .imageUrl("Sparkles")
                        .basePrice(300.0)
                        .build(),
                    ServiceCategory.builder()
                        .name("Appliance Repair")
                        .description("Repairs for refrigerators, washing machines, microwaves, air conditioners, and TVs.")
                        .imageUrl("Wrench")
                        .basePrice(250.0)
                        .build(),
                    ServiceCategory.builder()
                        .name("Beauty Services")
                        .description("At-home salon, hair styling, facials, manicures, and massages for women and men.")
                        .imageUrl("Heart")
                        .basePrice(180.0)
                        .build(),
                    ServiceCategory.builder()
                        .name("Painting")
                        .description("Interior wall painting, touch-ups, wall design, and external plaster coating.")
                        .imageUrl("Paintbrush")
                        .basePrice(500.0)
                        .build(),
                    ServiceCategory.builder()
                        .name("Home Maintenance")
                        .description("Carpentry, masonry, door fittings, lock repairs, and minor home renovations.")
                        .imageUrl("Home")
                        .basePrice(400.0)
                        .build()
                );
                repository.saveAll(categories);
            }
        };
    }
}
