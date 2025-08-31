package com.systech.nexus.graphql.scalar;

import graphql.GraphQLContext;
import graphql.execution.CoercedVariables;
import graphql.language.StringValue;
import graphql.language.Value;
import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;
import graphql.schema.GraphQLScalarType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.UUID;

/**
 * Custom GraphQL scalar types for NEXUS HRMS
 */
@Configuration
public class CustomScalars {

    /**
     * UUID scalar type
     */
    public static final GraphQLScalarType UUID_SCALAR = GraphQLScalarType.newScalar()
        .name("UUID")
        .description("UUID scalar type")
        .coercing(new Coercing<UUID, String>() {
            @Override
            public String serialize(Object dataFetcherResult, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingSerializeException {
                if (dataFetcherResult instanceof UUID) {
                    return ((UUID) dataFetcherResult).toString();
                }
                throw new CoercingSerializeException("Expected a UUID object.");
            }

            @Override
            public UUID parseValue(Object input, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseValueException {
                try {
                    if (input instanceof String) {
                        return UUID.fromString((String) input);
                    }
                } catch (IllegalArgumentException e) {
                    throw new CoercingParseValueException("Invalid UUID format", e);
                }
                throw new CoercingParseValueException("Expected a String");
            }

            @Override
            public UUID parseLiteral(Value<?> input, CoercedVariables variables, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseLiteralException {
                if (input instanceof StringValue) {
                    try {
                        return UUID.fromString(((StringValue) input).getValue());
                    } catch (IllegalArgumentException e) {
                        throw new CoercingParseLiteralException("Invalid UUID format", e);
                    }
                }
                throw new CoercingParseLiteralException("Expected a StringValue");
            }
        })
        .build();

    /**
     * Date scalar type (LocalDate)
     */
    public static final GraphQLScalarType DATE_SCALAR = GraphQLScalarType.newScalar()
        .name("Date")
        .description("Date scalar type (YYYY-MM-DD)")
        .coercing(new Coercing<LocalDate, String>() {
            @Override
            public String serialize(Object dataFetcherResult, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingSerializeException {
                if (dataFetcherResult instanceof LocalDate) {
                    return ((LocalDate) dataFetcherResult).format(DateTimeFormatter.ISO_LOCAL_DATE);
                }
                throw new CoercingSerializeException("Expected a LocalDate object.");
            }

            @Override
            public LocalDate parseValue(Object input, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseValueException {
                try {
                    if (input instanceof String) {
                        return LocalDate.parse((String) input, DateTimeFormatter.ISO_LOCAL_DATE);
                    }
                } catch (DateTimeParseException e) {
                    throw new CoercingParseValueException("Invalid date format, expected YYYY-MM-DD", e);
                }
                throw new CoercingParseValueException("Expected a String");
            }

            @Override
            public LocalDate parseLiteral(Value<?> input, CoercedVariables variables, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseLiteralException {
                if (input instanceof StringValue) {
                    try {
                        return LocalDate.parse(((StringValue) input).getValue(), DateTimeFormatter.ISO_LOCAL_DATE);
                    } catch (DateTimeParseException e) {
                        throw new CoercingParseLiteralException("Invalid date format, expected YYYY-MM-DD", e);
                    }
                }
                throw new CoercingParseLiteralException("Expected a StringValue");
            }
        })
        .build();

    /**
     * DateTime scalar type (LocalDateTime)
     */
    public static final GraphQLScalarType DATETIME_SCALAR = GraphQLScalarType.newScalar()
        .name("DateTime")
        .description("DateTime scalar type (ISO 8601)")
        .coercing(new Coercing<LocalDateTime, String>() {
            @Override
            public String serialize(Object dataFetcherResult, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingSerializeException {
                if (dataFetcherResult instanceof LocalDateTime) {
                    return ((LocalDateTime) dataFetcherResult).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                }
                throw new CoercingSerializeException("Expected a LocalDateTime object.");
            }

            @Override
            public LocalDateTime parseValue(Object input, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseValueException {
                try {
                    if (input instanceof String) {
                        return LocalDateTime.parse((String) input, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    }
                } catch (DateTimeParseException e) {
                    throw new CoercingParseValueException("Invalid datetime format, expected ISO 8601", e);
                }
                throw new CoercingParseValueException("Expected a String");
            }

            @Override
            public LocalDateTime parseLiteral(Value<?> input, CoercedVariables variables, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseLiteralException {
                if (input instanceof StringValue) {
                    try {
                        return LocalDateTime.parse(((StringValue) input).getValue(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    } catch (DateTimeParseException e) {
                        throw new CoercingParseLiteralException("Invalid datetime format, expected ISO 8601", e);
                    }
                }
                throw new CoercingParseLiteralException("Expected a StringValue");
            }
        })
        .build();

    /**
     * Decimal scalar type (BigDecimal)
     */
    public static final GraphQLScalarType DECIMAL_SCALAR = GraphQLScalarType.newScalar()
        .name("Decimal")
        .description("Decimal scalar type for precise numeric values")
        .coercing(new Coercing<BigDecimal, String>() {
            @Override
            public String serialize(Object dataFetcherResult, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingSerializeException {
                if (dataFetcherResult instanceof BigDecimal) {
                    return ((BigDecimal) dataFetcherResult).toString();
                }
                if (dataFetcherResult instanceof Number) {
                    return BigDecimal.valueOf(((Number) dataFetcherResult).doubleValue()).toString();
                }
                throw new CoercingSerializeException("Expected a BigDecimal or Number object.");
            }

            @Override
            public BigDecimal parseValue(Object input, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseValueException {
                try {
                    if (input instanceof String) {
                        return new BigDecimal((String) input);
                    }
                    if (input instanceof Number) {
                        return BigDecimal.valueOf(((Number) input).doubleValue());
                    }
                } catch (NumberFormatException e) {
                    throw new CoercingParseValueException("Invalid decimal format", e);
                }
                throw new CoercingParseValueException("Expected a String or Number");
            }

            @Override
            public BigDecimal parseLiteral(Value<?> input, CoercedVariables variables, GraphQLContext graphQLContext, Locale locale) 
                throws CoercingParseLiteralException {
                if (input instanceof StringValue) {
                    try {
                        return new BigDecimal(((StringValue) input).getValue());
                    } catch (NumberFormatException e) {
                        throw new CoercingParseLiteralException("Invalid decimal format", e);
                    }
                }
                throw new CoercingParseLiteralException("Expected a StringValue");
            }
        })
        .build();

    /**
     * RuntimeWiring configurer to register custom scalars
     */
    @Bean
    public RuntimeWiringConfigurer runtimeWiringConfigurer() {
        return wiringBuilder -> wiringBuilder
            .scalar(UUID_SCALAR)
            .scalar(DATE_SCALAR)
            .scalar(DATETIME_SCALAR)
            .scalar(DECIMAL_SCALAR);
    }
}