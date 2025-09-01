🌤️ Cloudinary Groq Image

Uma aplicação Spring Boot 3 + Java 17 que integra Cloudinary para upload de imagens e utiliza Kafka para processar eventos de forma assíncrona.
O projeto também inclui migrações de banco via Flyway, documentação automática com OpenAPI/Swagger e suporte a Docker Compose para levantar dependências locais.


🚀 Tecnologias Utilizadas

Java 17

Spring Boot 3

Spring Web / Validation

Spring Kafka

Spring Data

Flyway

Cloudinary SDK

Swagger / OpenAPI

Docker Compose
```
Estrutura do Projeto
src/
└── main/
└── java/cloudinary/groq/image/
├── config/
│   ├── CloudinaryConfig.java        # Configuração Cloudinary
│   ├── KafkaConfig.java             # Configuração Kafka
│   └── OpenApiConfig.java           # Configuração Swagger/OpenAPI
│
├── controller/
│   ├── ImageApi.java                # Interface de API
│   └── ImageController.java         # Implementação dos endpoints REST
│
├── dtos/
│   └── GroqChatCompletionResponse.java # DTO de resposta da Groq API
│
├── entity/
│   └── Image.java                   # Entidade de imagem
│
├── exception/
│   └── dto/
│       └── RestExceptionHandler.java # Handler global de exceções
│
├── kafka/
│   ├── consumer/
│   │   └── ImageEventConsumer.java   # Consome eventos de imagem
│   ├── dto/
│   │   └── ImageUploadedEvent.java   # DTO de evento publicado
│   └── producer/
│       └── ImageEventProducer.java   # Publica eventos de imagem
│
├── repository/
│   └── ImageRepository.java          # Repositório JPA
│
├── service/
│   ├── CloudinaryService.java        # Serviço de upload Cloudinary
│   ├── GroqService.java              # Integração com Groq API
│   └── ImageService.java             # Regras de negócio de imagens
│
└── ApiApplication.java               # Classe principal
```

## 🔄 Fluxo de Processamento

**Upload →** Usuário envia a imagem via endpoint REST (/api/images/upload) junto com os metadados.

**Validação →** O sistema valida o arquivo (tipo, tamanho, metadados obrigatórios).

**Cloudinary →** A imagem é enviada para o Cloudinary, que retorna a URL pública.

**Kafka (Producer) →** Um evento ImageUploadedEvent é publicado no Kafka com as informações da imagem.

**Kafka (Consumer) →** O ImageEventConsumer escuta a fila e processa a mensagem de forma assíncrona.

**Processamento IA (GroqService) →**  A API da Groq é chamada para gerar/analisar descrições inteligentes baseadas na imagem.

**Persistência →** O resultado final (imagem + descrição enriquecida) é salvo no banco de dados via ImageRepository.


### 🛠️ Como rodar o projeto
```bash

1. Subir dependências com Docker
docker-compose up -d
# Compilar e executar
2. mvn spring-boot:run

```

## 📜 Endpoints da API

```
curl --location 'http://localhost:8080/api/images/upload' \
--form 'file=@"/home/abraaoinfo/Downloads/sorrindo-gratis-foto.jpeg"' \
--form 'meta="{\"name\":\"foto1\",\"type\":\"image/jpeg\",\"descrption\":\"uma foto de um sorriso lindo na praia\"}";type=application/json'

```
## 📜 Swagger UI

```
A documentação interativa da API está disponível em: [http://localhost:8080/swagger-ui/index.html]
```

## teste Realizados

![img.png](img.png)

![img_1.png](img_1.png)

