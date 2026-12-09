package pl.piomin.services;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;
import pl.piomin.services.functions.wallet.WalletRepository;
import pl.piomin.services.tools.StockTools;
import pl.piomin.services.tools.WalletTools;

@SpringBootApplication
public class SpringAIShowcase {

    public static void main(String[] args) {
        SpringApplication.run(SpringAIShowcase.class, args);
    }

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public StockTools stockTools(RestClient restClient) {
        return new StockTools(restClient);
    }

    @Bean
    public WalletTools walletTools(WalletRepository walletRepository) {
        return new WalletTools(walletRepository);
    }

    @Bean
    public ObservationRegistry observationRegistry() {
        return ObservationRegistry.create();
    }

//    @Bean
//    @ConditionalOnMissingBean(VectorStore.class)
//    VectorStore simpleVectorStore(EmbeddingModel embeddingModel) {
//        return SimpleVectorStore.builder(embeddingModel).build();
//    }

//    @Bean
//    public BatchingStrategy customTokenCountBatchingStrategy() {
//        return new TokenCountBatchingStrategy(
//                EncodingType.CL100K_BASE,  // Specify the encoding type
//                8000,                      // Set the maximum input token count
//                0.1,// Set the reserve percentage
//                new MediaContentFormatter(),
//                MetadataMode.ALL
//        );
//    }

}
