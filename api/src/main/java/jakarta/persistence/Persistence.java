/*
 * Copyright (c) 2008, 2025 Oracle and/or its affiliates and others. All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0,
 * or the Eclipse Distribution License v. 1.0 which is available at
 * http://www.eclipse.org/org/documents/edl-v10.php.
 *
 * SPDX-License-Identifier: EPL-2.0 OR BSD-3-Clause
 */

// Contributors:
//     Gavin King      - 4.0
//     Gavin King      - 3.2
//     Lukas Jungmann  - 3.2
//     Linda DeMichiel - 2.1
//     Linda DeMichiel - 2.0

package jakarta.persistence;

import java.util.List;
import java.util.Map;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.spi.PersistenceProvider;

import static jakarta.persistence.spi.PersistenceProviderResolverHolder.getPersistenceProviderResolver;

/**
 * Bootstrap class used to obtain an {@link EntityManagerFactory} in
 * Java SE environments.
 * {@snippet :
 * EntityManagerFactory factory =
 *         Persistence.createEntityManagerFactory("Library", // name of the persistence unit
 *                 // property overrides
 *                 Map.of(Persistence.ConnectionProperties.JDBC_USER, userName,
 *                        Persistence.ConnectionProperties.JDBC_PASSWORD, password));
 * }
 * Since {@link #createEntityManagerFactory} is an expensive operation,
 * and since the {@code EntityManagerFactory} is a heavyweight object,
 * the application program should create no more than one factory for
 * each persistence unit.
 *
 * <p>This class also allows schema management to be decoupled from
 * creation of the entity manager factory.
 * {@snippet :
 * Persistence.generateSchema("Library", // name of the persistence unit
 *         // property overrides
 *         Map.of(Persistence.SchemaManagementProperties.SCHEMAGEN_DATABASE_ACTION, "create",
 *                Persistence.ConnectionProperties.JDBC_USER, userName,
 *                Persistence.ConnectionProperties.JDBC_PASSWORD, password));
 * }
 *
 * <p>The {@code Persistence} class may be used to obtain a
 * {@link PersistenceUtil PersistenceUtil} instance in both Jakarta EE
 * and Java SE environments.
 * {@snippet :
 * boolean loaded = Persistence.getPersistenceUtil().isLoaded(entity);
 * }
 *
 * <p>The nested interfaces of this class list the standard configuration
 * properties defined by the Jakarta Persistence specification.
 *
 * @apiNote The {@code Persistence} class is available in a Jakarta EE
 * container environment. However, support for the Java SE bootstrapping
 * APIs is not required in container environments.
 *
 * @see PersistenceConfiguration
 * @see PersistenceProvider
 *
 * @since 1.0
 */
public final class Persistence {

    private Persistence() {
    }

    @Nonnull
    private static List<PersistenceProvider> getPersistenceProviders() {
        return getPersistenceProviderResolver().getPersistenceProviders();
    }

    /**
     * Create and return an {@link EntityManagerFactory} for the named
     * persistence unit.
     *
     * @param unitName the name of the persistence unit; usually the
     *                 name specified by the {@code name} attribute of
     *                 the {@code <persistence-unit>} element in the
     *                 {@code persistence.xml} file
     * @return an {@link EntityManagerFactory} for the named persistence
     *         unit
     * @apiNote This operation is very expensive. It should usually be
     *          called just once for each persistence unit.
     */
    @Nonnull
    public static EntityManagerFactory createEntityManagerFactory(@Nonnull String unitName) {
        return createEntityManagerFactory(unitName, null);
    }

    /**
     * Create and return an {@link EntityManagerFactory} for the named
     * persistence unit, using the given properties. Standard properties
     * are enumerated by {@link UnitProperties}, {@link CacheProperties},
     * {@link ConnectionProperties}, {@link JdbcProperties},
     * {@link DatabaseProperties}, {@link SchemaManagementProperties},
     * {@link ValidationProperties}, and {@link BeanManagementProperties}.
     * A provider might recognize additional vendor-specific properties.
     * Property values specified via the second argument of this method
     * override property values specified in the {@code persistence.xml}
     * file.
     *
     * @param unitName the name of the persistence unit; usually the name
     *                 specified by the {@code name} attribute of the
     *                 {@code <persistence-unit>} element in the
     *                 {@code persistence.xml} file
     * @param properties additional properties to use when creating the
     *                   factory. These properties may include properties
     *                   to control schema generation. The values of these
     *                   properties override any values that may have been
     *                   configured elsewhere.
     * @return an {@link EntityManagerFactory} for the named persistence
     *         unit
     * @apiNote This operation is very expensive. It should usually be
     *          called just once for each persistence unit.
     */
    @Nonnull
    public static EntityManagerFactory createEntityManagerFactory(@Nonnull String unitName,
                                                                  @Nullable Map<?,?> properties) {
        for (var provider : getPersistenceProviders()) {
            var entityManagerFactory = provider.createEntityManagerFactory(unitName, properties);
            if (entityManagerFactory != null) {
                return entityManagerFactory;
            }
        }

        throw new PersistenceException("No Persistence provider for EntityManager named " + unitName);
    }

    /**
     * Create and return an {@link EntityManagerFactory} for the named
     * persistence unit, using the given properties.
     *
     * @param configuration configuration of the persistence unit
     * @return the factory that creates {@link EntityManager}s configured
     *         according to the specified persistence unit
     * @apiNote This operation is very expensive. It should usually be
     *          called just once for each persistence unit.
     *
     * @since 3.2
     */
    @Nonnull
    public static EntityManagerFactory createEntityManagerFactory(@Nonnull PersistenceConfiguration configuration) {
        for (var provider : getPersistenceProviders()) {
            var entityManagerFactory = provider.createEntityManagerFactory(configuration);
            if (entityManagerFactory != null) {
                return entityManagerFactory;
            }
        }

        throw new PersistenceException("No Persistence provider for EntityManager named " + configuration.name());
    }

    /**
     * Create database schemas and/or tables and/or create DDL scripts
     * as determined by the supplied properties. Standard properties
     * are enumerated by {@link SchemaManagementProperties},
     * {@link DatabaseProperties}, {@link ConnectionProperties}, and
     * {@link UnitProperties}. A provider might recognize additional
     * vendor-specific properties. Property values specified via the
     * second argument of this method override property values
     * specified in the {@code persistence.xml} file.
     * <p>
     * Called when schema generation is to occur as a separate phase
     * from creation of the entity manager factory.
     *
     * @param unitName the name of the persistence unit; usually the
     *                 name specified by the {@code name} attribute
     *                 of the {@code <persistence-unit>} element in
     *                 the {@code persistence.xml} file
     * @param map properties for schema generation; these may also
     *            contain provider-specific properties. The values
     *            of these properties override any values that may
     *            have been configured elsewhere.
     * @throws PersistenceException if insufficient or inconsistent
     *         configuration information is provided or if schema
     *         generation otherwise fails.
     *
     * @since 2.1
     */
    public static void generateSchema(@Nonnull String unitName,
                                      @Nullable Map<?,?> map) {
        for (var provider : getPersistenceProviders()) {
            if (provider.generateSchema(unitName, map)) {
                return;
            }
        }

        throw new PersistenceException("No Persistence provider to generate schema named " + unitName);
    }

    /**
     * Create database schemas and/or tables and/or create DDL scripts
     * as determined by the supplied properties.
     * <p>
     * Called when schema generation is to occur as a separate phase
     * from creation of the entity manager factory.
     *
     * @param configuration configuration of the persistence unit
     * @throws PersistenceException if insufficient or inconsistent
     *         configuration information is provided or if schema
     *         generation otherwise fails.
     *
     * @since 4.0
     */
    public static void generateSchema(@Nonnull PersistenceConfiguration configuration) {
        for (var provider : getPersistenceProviders()) {
            if (provider.generateSchema(configuration)) {
                return;
            }
        }

        throw new PersistenceException("No Persistence provider to generate schema named " + configuration.name());
    }

    /**
     * Return the {@link PersistenceUtil} instance
     * @return {@link PersistenceUtil} instance
     * @since 2.0
     */
    @Nonnull
    public static PersistenceUtil getPersistenceUtil() {
       return new PersistenceUtilImpl();
    }


    /**
     * Implementation of the {@link PersistenceUtil} interface
     * @since 2.0
     */
    private static class PersistenceUtilImpl implements PersistenceUtil {
        @Override
        public boolean isLoaded(@Nonnull Object entity, @Nonnull String attributeName) {
            var providers = getPersistenceProviders();

            for (var provider : providers) {
                switch (provider.getProviderUtil().isLoadedWithoutReference(entity, attributeName)) {
                    case LOADED -> {
                        return true;
                    }
                    case NOT_LOADED -> {
                        return false;
                    }
                }
            }

            //None of the providers could determine the load state try isLoadedWithReference
            for (var provider : providers) {
                switch (provider.getProviderUtil().isLoadedWithReference(entity, attributeName)) {
                    case LOADED -> {
                        return true;
                    }
                    case NOT_LOADED -> {
                        return false;
                    }
                }
            }

            //None of the providers could determine the load state.
            return true;
        }

        @Override
        public boolean isLoaded(@Nonnull Object entity) {
            for (var provider : getPersistenceProviders()) {
                switch (provider.getProviderUtil().isLoaded(entity)) {
                    case LOADED -> {
                        return true;
                    }
                    case NOT_LOADED -> {
                        return false;
                    }
                }
            }
            //None of the providers could determine the load state
            return true;
        }
    }

    /**
     * Properties used to override elements the configuration of a persistence unit
     * in {@code persistence.xml}. Clients of the {@link PersistenceConfiguration}
     * class should not use these properties.
     * @since 4.0
     */
    public interface UnitProperties {
        /**
         * The name of a class implementing {@link PersistenceProvider}.
         */
        String PERSISTENCE_PROVIDER = "jakarta.persistence.provider";

        /**
         * String specifying a {@link PersistenceUnitTransactionType}.
         */
        String PERSISTENCE_UNIT_TRANSACTION_TYPE = "jakarta.persistence.transactionType";

        /**
         * The JNDI name of a JTA data source used by the persistence provider to obtain database
         * connections.
         */
        String PERSISTENCE_UNIT_JTA_DATASOURCE = "jakarta.persistence.jtaDataSource";

        /**
         * The JNDI name of a non-JTA data source used by the persistence provider to obtain database
         * connections.
         */
        String PERSISTENCE_UNIT_NON_JTA_DATASOURCE = "jakarta.persistence.nonJtaDataSource";

        /**
         * The fully-qualified class name of an annotation annotated {@code jakarta.inject.Qualifier}.
         * This qualifier annotation may be used to disambiguate the persistence unit for the
         * purposes of dependency injection.
         */
        String PERSISTENCE_UNIT_BEAN_QUALIFIERS = "jakarta.persistence.qualifiers";

        /**
         * The fully-qualified class name of an annotation annotated {@code jakarta.inject.Scope}
         * or {@code jakarta.enterprise.context.NormalScope}. This scope annotation may be used to
         * determine the scope of a persistence context for the purposes of dependency injection.
         */
        String PERSISTENCE_UNIT_BEAN_SCOPE = "jakarta.persistence.scope";

        /**
         * String specifying the default fetch type for one-to-one and many-to-one associations,
         * which must be either {@link FetchType#EAGER EAGER} or {@link FetchType#LAZY LAZY}.
         */
        String PERSISTENCE_UNIT_DEFAULT_TO_ONE_FETCH_TYPE = "jakarta.persistence.defaultToOneFetchType";
    }

    /**
     * Properties used to configure the second-level cache.
     * @since 4.0
     */
    public interface CacheProperties {
        /**
         * String specifying a {@link SharedCacheMode}.
         *
         * <p>Defined for use with
         * {@link Persistence#createEntityManagerFactory(String, Map)}.
         * Clients of the {@link PersistenceConfiguration} class
         * should use {@link PersistenceConfiguration#sharedCacheMode(SharedCacheMode)}.
         */
        String CACHE_MODE = "jakarta.persistence.sharedCache.mode";
    }

    /**
     * Properties used to connect to the database via JDBC in Java SE.
     * @since 4.0
     */
    public interface ConnectionProperties {
        /**
         * Fully qualified name of the JDBC driver class.
         */
        String JDBC_DRIVER = "jakarta.persistence.jdbc.driver";

        /**
         * JDBC URL.
         */
        String JDBC_URL = "jakarta.persistence.jdbc.url";

        /**
         * Username for JDBC authentication.
         */
        String JDBC_USER = "jakarta.persistence.jdbc.user";

        /**
         * Password for JDBC authentication.
         */
        String JDBC_PASSWORD = "jakarta.persistence.jdbc.password";

        /**
         * An instance of {@code javax.sql.DataSource}.
         */
        String JDBC_DATASOURCE = "jakarta.persistence.dataSource";
    }

    /**
     * Properties used to optimize the interaction with JDBC.
     * @since 4.0
     */
    public interface JdbcProperties {
        /**
         * Override the default {@linkplain java.sql.Statement#setFetchSize JDBC fetch size}.
         * @since 4.0
         */
        String JDBC_FETCH_SIZE = "jakarta.persistence.jdbc.fetchSize";

        /**
         * Enable {@linkplain java.sql.Statement#executeBatch JDBC statement batching}
         * by setting a batch size.
         * <p>This setting is a hint.
         * @since 4.0
         */
        String JDBC_BATCH_SIZE = "jakarta.persistence.jdbc.batchSize";

        /**
         * Default pessimistic lock timeout hint.
         */
        String LOCK_TIMEOUT = "jakarta.persistence.lock.timeout";

        /**
         * Default {@linkplain java.sql.Statement#setQueryTimeout query timeout} hint.
         */
        String QUERY_TIMEOUT = "jakarta.persistence.query.timeout";
    }

    /**
     * Properties used to specify the database platform when JDBC metadata is not available.
     * @since 4.0
     */
    public interface DatabaseProperties {
        /**
         * The value returned by {@link java.sql.DatabaseMetaData#getDatabaseProductName()},
         * for use when JDBC metadata is not available.
         * @since 4.0
         */
        String DATABASE_PRODUCT_NAME = "jakarta.persistence.database-product-name";

        /**
         * The value returned by {@link java.sql.DatabaseMetaData#getDatabaseMajorVersion()},
         * for use when JDBC metadata is not available.
         * @since 4.0
         */
        String DATABASE_MAJOR_VERSION = "jakarta.persistence.database-major-version";

        /**
         * The value returned by {@link java.sql.DatabaseMetaData#getDatabaseMinorVersion()},
         * for use when JDBC metadata is not available.
         * @since 4.0
         */
        String DATABASE_MINOR_VERSION = "jakarta.persistence.database-minor-version";
    }

    /**
     * Properties used to control the schema management tooling.
     * @since 4.0
     */
    public interface SchemaManagementProperties {
        /**
         * The action to be performed against the database.
         *
         * <p>Standard actions are: {@code none}, {@code create},
         * {@code drop}, {@code drop-and-create}, {@code validate},
         * {@code populate}.
         *
         * @see SchemaManagementAction
         * @see PersistenceConfiguration#schemaManagementDatabaseAction(SchemaManagementAction)
         */
        String SCHEMAGEN_DATABASE_ACTION = "jakarta.persistence.schema-generation.database.action";

        /**
         * The action to be generated as a SQL script.
         *
         * <p>The script is generated in the location specified by
         * {@value #SCHEMAGEN_CREATE_TARGET} or {@value #SCHEMAGEN_DROP_TARGET}.
         *
         * <p>Standard actions are: {@code none}, {@code create},
         * {@code drop}, {@code drop-and-create}.
         *
         * @see SchemaManagementAction
         * @see PersistenceConfiguration#schemaManagementScriptsAction(SchemaManagementAction)
         */
        String SCHEMAGEN_SCRIPTS_ACTION = "jakarta.persistence.schema-generation.scripts.action";

        /**
         * The source of artifacts to be created.
         *
         * <p>Standard sources are: {@code metadata}, {@code script},
         * {@code metadata-then-script}, {@code script-then-metadata}.
         *
         * <p>The location of the script source is specified by
         * {@value #SCHEMAGEN_CREATE_SCRIPT_SOURCE}.
         */
        String SCHEMAGEN_CREATE_SOURCE = "jakarta.persistence.schema-generation.create-source";

        /**
         * The source of artifacts to be dropped.
         *
         * <p>Standard sources are: {@code metadata}, {@code script},
         * {@code metadata-then-script}, {@code script-then-metadata}.
         *
         * <p>The location of the script source is specified by
         * {@value #SCHEMAGEN_DROP_SCRIPT_SOURCE}.
         */
        String SCHEMAGEN_DROP_SOURCE = "jakarta.persistence.schema-generation.drop-source";

        /**
         * An application-provided SQL script to be executed when the
         * schema is created.
         * <p>
         * An instance of {@link java.io.Reader} or a string specifying
         * the file URL of the DDL script.
         */
        String SCHEMAGEN_CREATE_SCRIPT_SOURCE = "jakarta.persistence.schema-generation.create-script-source";

        /**
         * An application-provided SQL script to be executed when the
         * schema is dropped.
         * <p>
         * An instance of {@link java.io.Reader} or a string specifying
         * the file URL of the DDL script.
         */
        String SCHEMAGEN_DROP_SCRIPT_SOURCE = "jakarta.persistence.schema-generation.drop-script-source";

        /**
         * An application-provided SQL script to be executed after the
         * schema is created, typically used for loading data.
         * <p>
         * An instance of {@link java.io.Reader} or a string specifying
         * the file URL of the DML script.
         */
        String SCHEMAGEN_LOAD_SCRIPT_SOURCE = "jakarta.persistence.sql-load-script-source";

        /**
         * The provider-generated SQL script which creates the schema
         * when {@value SCHEMAGEN_SCRIPTS_ACTION} is set.
         * <p>
         * An instance of {@link java.io.Writer} or a string specifying
         * the file URL of the DDL script.
         */
        String SCHEMAGEN_CREATE_TARGET = "jakarta.persistence.schema-generation.scripts.create-target";

        /**
         * The provider-generated SQL script which drops the schema
         * when {@value SCHEMAGEN_SCRIPTS_ACTION} is set.
         * <p>
         * An instance of {@link java.io.Writer} or a string specifying
         * the file URL of the DDL script.
         */
        String SCHEMAGEN_DROP_TARGET = "jakarta.persistence.schema-generation.scripts.drop-target";

        /**
         * Specifies whether the persistence provider creates database schemas
         * in addition to creating database objects such as tables, sequences,
         * constraints, and so on. The value {@code true} specifies that the
         * persistence provider creates schemas in the database or generates
         * DDL containing {@code CREATE SCHEMA} commands.
         * <p>
         * If this property is not supplied, the provider does not create database
         * schemas.
         * @since 4.0
         */
        String SCHEMAGEN_CREATE_SCHEMAS = "jakarta.persistence.schema-generation.create-database-schemas";

        /**
         * Supplies a JDBC {@code Connection} to use for executing schema
         * management {@linkplain #SCHEMAGEN_DATABASE_ACTION actions} on the
         * database. If not specified, the persistence provider uses the
         * {@code DataSource} configured for use by the persistence unit to
         * obtain a JDBC connection.
         * @since 4.0
         */
        String SCHEMAGEN_CONNECTION = "jakarta.persistence.schema-generation.connection";
    }

    /**
     * Properties used to control the integration with Jakarta Validation.
     * @since 4.0
     */
    public interface ValidationProperties {
        /**
         * An instance of {@code jakarta.validation.ValidatorFactory}.
         */
        String VALIDATION_FACTORY = "jakarta.persistence.validation.factory";

        /**
         * Target groups for validation at {@link PrePersist}.
         */
        String VALIDATION_GROUP_PRE_PERSIST = "jakarta.persistence.validation.group.pre-persist";

        /**
         * Target groups for validation at {@link PreMerge}.
         *
         * @since 4.0
         */
        String VALIDATION_GROUP_PRE_MERGE = "jakarta.persistence.validation.group.pre-merge";

        /**
         * Target groups for validation at {@link PreRemove}.
         */
        String VALIDATION_GROUP_PRE_REMOVE = "jakarta.persistence.validation.group.pre-remove";

        /**
         * Target groups for validation at {@link PreInsert}.
         *
         * @since 4.0
         */
        String VALIDATION_GROUP_PRE_INSERT = "jakarta.persistence.validation.group.pre-insert";

        /**
         * Target groups for validation at {@link PreUpdate}.
         */
        String VALIDATION_GROUP_PRE_UPDATE = "jakarta.persistence.validation.group.pre-update";

        /**
         * Target groups for validation at {@link PreUpsert}.
         *
         * @since 4.0
         */
        String VALIDATION_GROUP_PRE_UPSERT = "jakarta.persistence.validation.group.pre-upsert";

        /**
         * Target groups for validation at {@link PreDelete}.
         *
         * @since 4.0
         */
        String VALIDATION_GROUP_PRE_DELETE = "jakarta.persistence.validation.group.pre-delete";

        /**
         * String specifying a {@link ValidationMode}.
         *
         * <p>Defined for use with
         * {@link Persistence#createEntityManagerFactory(String, Map)}.
         * Clients of the {@link PersistenceConfiguration} class
         * should use {@link PersistenceConfiguration#validationMode(ValidationMode)}.
         */
        String VALIDATION_MODE = "jakarta.persistence.validation.mode";
    }

    /**
     * Properties used to control the integration with CDI.
     * @since 4.0
     */
    public interface BeanManagementProperties {
        /**
         * An instance of {@code jakarta.enterprise.inject.spi.BeanManager}.
         */
        String BEAN_MANAGER = "jakarta.persistence.bean.manager";
    }
}
