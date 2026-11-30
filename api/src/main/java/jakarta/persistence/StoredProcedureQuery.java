/*
 * Copyright (c) 2011, 2025 Oracle and/or its affiliates. All rights reserved.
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
//     Linda DeMichiel - 2.1

package jakarta.persistence;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.metamodel.Type;
import jakarta.persistence.sql.ResultSetMapping;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * Interface used to control execution of a stored procedure query.
 * <p>
 * Before a stored procedure can be executed, each of its parameters
 * must be explicitly registered by specifying:
 * <ul>
 * <li>the type of the parameter,
 * <li>its position or name, and
 * <li>whether its mode is {@link ParameterMode#IN IN},
 *     {@link ParameterMode#OUT OUT}, {@link ParameterMode#INOUT INOUT},
 *     or {@link ParameterMode#REF_CURSOR REF_CURSOR}.
 * </ul>
 * <p>
 * Each parameter is registered by calling a registration method
 * such as {@link #registerParameter(int, Class, ParameterMode)}
 * or {@link #registerParameter(String, Class, ParameterMode)},
 * depending on whether it is a positional or named parameter.
 * <p>
 * Stored procedure query execution may be controlled in accordance with 
 * the following:
 * <ul>
 * <li>The {@link #setParameter} methods are used to set the values of
 * all required {@code IN} and {@code INOUT} parameters. It is not
 * required to set the values of stored procedure parameters for which
 * default values have been defined by the stored procedure.</li>
 * <li> When {@link #getResultList} and {@link #getSingleResult} are
 * called on a {@code StoredProcedureQuery} object, the provider calls
 * {@link #execute} on an unexecuted stored procedure query before
 * processing {@code getResultList} or {@code getSingleResult}.</li>
 * <li> When {@link #executeUpdate} is called on a
 * {@code StoredProcedureQuery} object, the provider will call
 * {@link #execute} on an unexecuted stored procedure query, followed
 * by {@link #getUpdateCount}. The results of {@code executeUpdate} will
 * be those of {@code getUpdateCount}.</li>
 * <li> The {@link #execute} method supports both the simple case where
 * scalar results are passed back only via {@code INOUT} and {@code OUT}
 * parameters as well as the most general case (multiple result sets
 * and/or update counts, possibly also in combination with output
 * parameter values).</li>
 * <li> The {@code execute} method returns true if the first result is
 * a result set, and false if it is an update count or there are no
 * results other than through {@code INOUT} and {@code OUT} parameters,
 * if any.</li>
 * <li> If the {@code execute} method returns true, the pending result
 * set can be obtained by calling {@link #getResultList} or
 * {@link #getSingleResult}.</li>
 * <li> The {@link #hasMoreResults} method can then be used to test for
 * further results.</li>
 * <li> If {@code execute} or {@code hasMoreResults} returns false, the
 * {@link #getUpdateCount} method can be called to obtain the pending
 * result if it is an update count. The {@code getUpdateCount} method
 * will return either the update count (zero or greater) or -1 if there
 * is no update count, that is, either the next result is a result set
 * or there is no next update count.</li>
 * <li> For portability, results that correspond to JDBC result sets
 * and update counts need to be processed before the values of any
 * {@code INOUT} or {@code OUT} parameters are extracted.</li>
 * <li> After results returned through {@link #getResultList} and
 * {@link #getUpdateCount} have been exhausted, results returned through
 * {@code INOUT} and {@code OUT} parameters can be retrieved.</li>
 * <li> The {@link #getOutputParameterValue} methods are used to
 * retrieve the values passed back from the procedure through
 * {@code INOUT} and {@code OUT} parameters.</li>
 * <li> When using {@code REF_CURSOR} parameters for result sets the
 * update counts should be exhausted before calling {@link #getResultList}
 * to retrieve the result set. Alternatively, the {@code REF_CURSOR}
 * result set can be retrieved through {@link #getOutputParameterValue}.
 * Result set mappings are applied to results corresponding to
 * {@code REF_CURSOR} parameters in the order the {@code REF_CURSOR}
 * parameters were registered with the query.</li>
 * <li> In the simplest case, where results are returned only via
 * {@code INOUT} and {@code OUT} parameters, {@code execute} can be
 * followed immediately by calls to {@link #getOutputParameterValue}.
 * </li>
 * </ul>
 *
 * @see Query
 * @see Parameter
 *
 * @since 2.1
 */
public interface StoredProcedureQuery extends Query, AutoCloseable {

    /**
     * Set a query property or hint. Properties defined by this
     * specification must be observed by the persistence provider.
     * Vendor-specific hints that are not recognized by a provider
     * must be silently ignored. Portable applications should not
     * rely on the standard timeout hint; depending on the database
     * in use, this hint may or may not be observed.
     *
     * @param hintName The name of the property or hint
     * @param value The value for the property or hint
     * @return the same query instance
     * @throws IllegalArgumentException if the given property or
     *         hint name is recognized by the provider, but the
     *         second argument is not a legal value for the given
     *         property or hint
     *
     * @apiNote The use of named hints lacks type safety compared
     *          to the use of {@linkplain Option options}.
     */
    @Override
    @Nonnull
    StoredProcedureQuery setHint(@Nonnull String hintName, @Nullable Object value);

    /**
     * Bind an argument to a parameter of this query respresented as
     * a {@link Parameter} object.
     *
     * @param parameter The parameter object
     * @param value The argument to the parameter
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter does not
     *         correspond to a parameter of the query
     */
    @Override
    @Nonnull
    <T> StoredProcedureQuery setParameter(@Nonnull Parameter<T> parameter,
                                          @Nullable T value);

    /**
     * Bind an instance of {@link Calendar} to a {@link Parameter} object.
     *
     * @param param The parameter object
     * @param value The argument to the parameter
     * @param temporalType A {@linkplain TemporalType temporal type}
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter does not
     *         correspond to a parameter of the query
     * @deprecated Newly written code should use the date/time types
     *             defined in {@link java.time}.
     */
    @Deprecated(since = "3.2")
    @Override
    @Nonnull
    StoredProcedureQuery setParameter(@Nonnull Parameter<Calendar> param,
                                      @Nullable Calendar value,
                                      @Nonnull TemporalType temporalType);

    /**
     * Bind an instance of {@link Date} to a {@link Parameter} object.
     *
     * @param param The parameter object
     * @param value The argument to the parameter
     * @param temporalType A {@linkplain TemporalType temporal type}
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter does not
     *         correspond to a parameter of the query
     * @deprecated Newly written code should use the date/time types
     *             defined in {@link java.time}.
     */
    @Deprecated(since = "3.2")
    @Override
    @Nonnull
    StoredProcedureQuery setParameter(@Nonnull Parameter<Date> param,
                                      @Nullable Date value,
                                      @Nonnull TemporalType temporalType);

    /**
     * Bind an argument value to a named parameter.
     *
     * @param name The name of the parameter
     * @param value The argument to the parameter
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter name does 
     *         not correspond to a parameter of the query, or if the
     *         argument is of incompatible type
     */
    @Override
    @Nonnull
    StoredProcedureQuery setParameter(@Nonnull String name, @Nullable Object value);

    /**
     * Bind an instance of {@link Calendar} to a named parameter.
     * 
     * @param name The name of the parameter
     * @param value The argument to the parameter
     * @param temporalType A {@linkplain TemporalType temporal type}
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter name does 
     *         not correspond to a parameter of the query, or if the
     *         value argument is of incompatible type
     * @deprecated Newly written code should use the date/time types
     *             defined in {@link java.time}.
     */
    @Deprecated(since = "3.2") @Override
    @Nonnull
    StoredProcedureQuery setParameter(@Nonnull String name,
                                      @Nullable Calendar value,
                                      @Nonnull TemporalType temporalType);

    /**
     * Bind an instance of {@link Date} to a named parameter.
     * 
     * @param name The name of the parameter
     * @param value The argument to the parameter
     * @param temporalType A {@linkplain TemporalType temporal type}
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter name does 
     *         not correspond to a parameter of the query, or if the
     *         value argument is of incompatible type
     * @deprecated Newly written code should use the date/time types
     *             defined in {@link java.time}.
     */
    @Deprecated(since = "3.2") @Override
    @Nonnull
    StoredProcedureQuery setParameter(@Nonnull String name,
                                      @Nullable Date value,
                                      @Nonnull TemporalType temporalType);

    /**
     * Bind an argument value to a positional parameter.
     *
     * @param position The parameter position
     * @param value The argument to the parameter
     * @return the same query instance
     * @throws IllegalArgumentException if the given position does
     *         not correspond to a positional parameter of the query,
     *         or if the argument is of incompatible type
     */
    @Override
    @Nonnull
    StoredProcedureQuery setParameter(int position, @Nullable Object value);

    /**
     * Bind an instance of {@link Calendar} to a positional
     * parameter.
     *
     * @param position The parameter position
     * @param value The argument to the parameter
     * @param temporalType A {@linkplain TemporalType temporal type}
     * @return the same query instance
     * @throws IllegalArgumentException if the given position does
     *         not correspond to a positional parameter of the query,
     *         or if the argument is of incompatible type
     * @deprecated Newly written code should use the date/time types
     *             defined in {@link java.time}.
     */
    @Override
    @Deprecated(since = "3.2")
    @Nonnull
    StoredProcedureQuery setParameter(int position,
                                      @Nullable Calendar value,
                                      @Nonnull TemporalType temporalType);

    /**
     * Bind an instance of {@link Date} to a positional parameter.
     *
     * @param position The parameter position
     * @param value The argument to the parameter
     * @param temporalType A {@linkplain TemporalType temporal type}
     * @return the same query instance
     * @throws IllegalArgumentException if the given position does
     *         not correspond to a positional parameter of the query,
     *         or if the argument is of incompatible type
     * @deprecated Newly written code should use the date/time types
     *             defined in {@link java.time}.
     */
    @Override
    @Deprecated(since = "3.2")
    @Nonnull
    StoredProcedureQuery setParameter(int position,
                                      @Nullable Date value,
                                      @Nonnull TemporalType temporalType);

    /**
     * Bind an argument value to a named parameter, explicitly
     * specifying the parameter type. This is most useful when
     * the argument might be null.
     *
     * @param name The name of the parameter
     * @param value The argument to the parameter
     * @param type A class object representing the parameter type
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter name does
     *         not correspond to a parameter of the query, or if
     *         the argument is of incompatible type
     * @since 4.0
     */
    @Override
    @Nonnull
    <P> StoredProcedureQuery setParameter(@Nonnull String name, @Nullable P value,
                                          @Nonnull Class<P> type);

    /**
     * Bind an argument value to a named parameter, explicitly
     * specifying the parameter type. This is most useful when
     * the binding is affected by an attribute converter.
     *
     * @param name The name of the parameter
     * @param value The argument to the parameter
     * @param type The {@link Type} of the parameter
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter name does
     *         not correspond to a parameter of the query, or if
     *         the argument is of incompatible type
     * @since 4.0
     */
    @Override
    @Nonnull
    <P> StoredProcedureQuery setParameter(@Nonnull String name, @Nullable P value,
                                          @Nonnull Type<P> type);

    /**
     * Bind an argument value to a named parameter, explicitly
     * specifying an {@linkplain AttributeConverter attribute
     * converter} to use.
     *
     * @param name The name of the parameter
     * @param value The argument to the parameter
     * @param converter The class of the attribute converter
     * @return the same query instance
     * @throws IllegalArgumentException if the parameter name does
     *         not correspond to a parameter of the query, or if
     *         the argument is of incompatible type
     * @since 4.0
     */
    @Override
    @Nonnull
    <P> StoredProcedureQuery setConvertedParameter(@Nonnull String name, @Nullable P value,
                                                   @Nonnull Class<? extends AttributeConverter<P, ?>> converter);

    /**
     * Bind an argument value to a positional parameter, explicitly
     * specifying the parameter type. This is most useful when
     * the argument might be null.
     *
     * @param position position
     * @param value The argument to the parameter
     * @param type A class object representing the parameter type
     * @return the same query instance
     * @throws IllegalArgumentException if the given position does
     *         not correspond to a positional parameter of the query,
     *         or if the argument is of incompatible type
     * @since 4.0
     */
    @Override
    @Nonnull
    <P> StoredProcedureQuery setParameter(int position, @Nullable P value,
                                          @Nonnull Class<P> type);

    /**
     * Bind an argument value to a positional parameter, explicitly
     * specifying the parameter type. This is most useful when
     * the binding is affected by an attribute converter.
     *
     * @param position position
     * @param value The argument to the parameter
     * @param type The {@link Type} of the parameter
     * @return the same query instance
     * @throws IllegalArgumentException if the given position does
     *         not correspond to a positional parameter of the query,
     *         or if the argument is of incompatible type
     * @since 4.0
     */
    @Override
    @Nonnull
    <P> StoredProcedureQuery setParameter(int position, @Nullable P value,
                                          @Nonnull Type<P> type);

    /**
     * Bind an argument value to a named parameter, explicitly
     * specifying an {@linkplain AttributeConverter attribute
     * converter} to use.
     *
     * @param position The parameter position
     * @param value The argument to the parameter
     * @param converter The class of the attribute converter
     * @return the same query instance
     * @throws IllegalArgumentException if the given position does
     *         not correspond to a parameter of the query, or if
     *         the argument is of incompatible type
     * @since 4.0
     */
    @Override
    @Nonnull
    <P> StoredProcedureQuery setConvertedParameter(int position, @Nullable P value,
                                                   @Nonnull Class<? extends AttributeConverter<P, ?>> converter);

    /**
     * Bind arguments to every positional parameter of the stored
     * procedure.
     * <p>
     * The <em>n</em>th argument is bound to the positional
     * parameter {@code ?n}.
     * @param arguments The arguments to positional parameters
     * @return the same query instance
     * @throws IllegalArgumentException if the number of arguments
     *         is not exactly the same as the number of positional
     *         parameters, or if one of the arguments is of an
     *         incompatible type
     * @since 4.0
     */
    @Nonnull
    @Override
    StoredProcedureQuery setParameters(@Nonnull Object... arguments);

    /**
     * Bind an argument to a parameter of the stored procedure.
     * @param argument The argument to bind
     * @return the same stored procedure instance
     * @throws IllegalArgumentException if the argument does not
     *         match a parameter of the stored procedure
     * @since 4.0
     */
    @Nonnull
    @Override
    StoredProcedureQuery setArgument(@Nonnull Parameter.Argument<?> argument);

    /**
     * Bind arguments to the parameters of the stored procedure.
     * @param arguments The arguments to bind
     * @return the same stored procedure instance
     * @throws IllegalArgumentException if the number of arguments
     *         is not exactly the same as the number of parameters,
     *         if one of the arguments does not match a parameter of
     *         the stored procedure, or if multiple arguments are
     *         provided for the same parameter
     * @since 4.0
     */
    @Nonnull
    @Override
    StoredProcedureQuery setArguments(@Nonnull List<? extends Parameter.Argument<?>> arguments);

    /**
     * Set the {@linkplain QueryFlushMode query flush mode} to be
     * used when the query is executed. This flush mode overrides
     * the {@linkplain EntityManager#getFlushMode flush mode type
     * of the entity manager}.
     *
     * @param flushMode The new flush mode
     * @return the same query instance
     *
     * @since 4.0
     */
    @Override
    @Nonnull
    StoredProcedureQuery setQueryFlushMode(@Nonnull QueryFlushMode flushMode);

    /**
     * Set the {@linkplain FlushModeType flush mode type} to be
     * used when the query is executed. This flush mode overrides
     * the {@linkplain EntityManager#getFlushMode flush mode type
     * of the entity manager}.
     *
     * @param flushMode The new flush mode
     * @return the same query instance
     *
     * @deprecated Use {@link #setQueryFlushMode(QueryFlushMode)}.
     */
    @Override
    @Deprecated
    @Nonnull
    StoredProcedureQuery setFlushMode(@Nonnull FlushModeType flushMode);

    /**
     * Set the {@linkplain CacheRetrieveMode cache retrieval mode}
     * in effect during query execution. This cache retrieval mode
     * overrides the {@linkplain EntityManager#getCacheRetrieveMode
     * cache retrieve mode of the entity manager}.
     *
     * @param cacheRetrieveMode The new cache retrieval mode
     * @return the same query instance
     * @since 3.2
     */
    @Override @SuppressWarnings("removal")
    @Nonnull
    StoredProcedureQuery setCacheRetrieveMode(@Nonnull CacheRetrieveMode cacheRetrieveMode);

    /**
     * Set the {@linkplain CacheStoreMode cache storage mode} in
     * effect during query execution. This cache storage mode
     * overrides the {@linkplain EntityManager#getCacheStoreMode
     * cache storage mode of the entity manager}.
     *
     * @param cacheStoreMode The new cache storage mode
     * @return the same query instance
     * @since 3.2
     */
    @Override @SuppressWarnings("removal")
    @Nonnull
    StoredProcedureQuery setCacheStoreMode(@Nonnull CacheStoreMode cacheStoreMode);

    /**
     * Set the query timeout, in milliseconds. This is a hint,
     * and is an alternative to {@linkplain #setHint setting
     * the hint} {@code jakarta.persistence.query.timeout}.
     *
     * @param timeout the timeout, in milliseconds, or null to
     *                indicate no timeout
     * @return the same query instance
     * @since 3.2
     */
    @Override
    @Nonnull
    StoredProcedureQuery setTimeout(@Nullable Integer timeout);

    /**
     * Set the query timeout. This is a hint.
     *
     * @param timeout the timeout, or null to indicate no timeout
     * @return the same query instance
     * @since 4.0
     */
    @Override
    @Nonnull
    StoredProcedureQuery setTimeout(@Nullable Timeout timeout);

    /**
     * Mark this as a call to a stored procedure with a result
     * parameter and register the type of the result parameter.
     * This is typically required when calling a stored function.
     * The result may be retrieved after execution by calling
     * {@link #getOutputParameterValue(Parameter)}.
     * @param resultType the type of the result parameter
     * @param <T> the result parameter type
     * @return an object representing the parameter, which may
     *         be passed to {@link #setParameter(Parameter, Object)}
     *         and {@link #getOutputParameterValue(Parameter)}
     * @since 4.0
     */
    @Nonnull
    <T> Parameter<T> registerResultParameter(@Nonnull Class<T> resultType);

    /**
     * Register a positional parameter. The result of an
     * {@code OUT} parameter may be retrieved after execution
     * by calling {@link #getOutputParameterValue(Parameter)}.
     * All parameters must be registered.
     * @param position the parameter position
     * @param type the type of the parameter
     * @param mode the parameter mode
     * @param <T> the parameter type
     * @return an object representing the parameter, which may
     *         be passed to {@link #setParameter(Parameter, Object)}
     *         and {@link #getOutputParameterValue(Parameter)}
     * @since 4.0
     */
    @Nonnull
    <T> Parameter<T> registerParameter(int position, @Nonnull Class<T> type,
                                       @Nonnull ParameterMode mode);

    /**
     * Register a named parameter. The result of an
     * {@code OUT} parameter may be retrieved after execution
     * by calling {@link #getOutputParameterValue(Parameter)}.
     * All parameters must be registered.
     * @param parameterName the name of the parameter as registered
     *                      or specified in metadata
     * @param type the type of the parameter
     * @param mode the parameter mode
     * @param <T> the parameter type
     * @return an object representing the parameter, which may
     *         be passed to {@link #setParameter(Parameter, Object)}
     *         and {@link #getOutputParameterValue(Parameter)}
     * @since 4.0
     */
    @Nonnull
    <T> Parameter<T> registerParameter(@Nonnull String parameterName,
                                       @Nonnull Class<T> type,
                                       @Nonnull ParameterMode mode);

    /**
     * Register a positional parameter whose value is bound via
     * a {@linkplain AttributeConverter converter}. The result of
     * an {@code OUT} parameter may be retrieved after execution
     * by calling {@link #getOutputParameterValue(Parameter)}.
     * All parameters must be registered.
     * @param position the parameter position
     * @param converter the class of the attribute converter
     * @param mode the parameter mode
     * @param <T> the parameter type
     * @return an object representing the parameter, which may
     *         be passed to {@link #setParameter(Parameter, Object)}
     *         and {@link #getOutputParameterValue(Parameter)}
     * @since 4.0
     */
    @Nonnull
    <T> Parameter<T> registerConvertedParameter(int position,
                                                @Nonnull Class<? extends AttributeConverter<T,?>> converter,
                                                @Nonnull ParameterMode mode);

    /**
     * Register a named parameter whose value is bound via a
     * {@linkplain AttributeConverter converter}. The result of
     * an {@code OUT} parameter may be retrieved after execution
     * by calling {@link #getOutputParameterValue(Parameter)}.
     * All parameters must be registered.
     * @param parameterName the name of the parameter as registered
     *                      or specified in metadata
     * @param converter the class of the attribute converter
     * @param mode the parameter mode
     * @param <T> the parameter type
     * @return an object representing the parameter, which may
     *         be passed to {@link #setParameter(Parameter, Object)}
     *         and {@link #getOutputParameterValue(Parameter)}
     * @since 4.0
     */
    @Nonnull
    <T> Parameter<T> registerConvertedParameter(@Nonnull String parameterName,
                                                @Nonnull Class<? extends AttributeConverter<T,?>> converter,
                                                @Nonnull ParameterMode mode);

    /**
     * Register a positional parameter.
     * All parameters must be registered.
     * @param position  parameter position
     * @param type  type of the parameter
     * @param mode  parameter mode 
     * @return the same query instance
     */
    @Nonnull
    StoredProcedureQuery registerStoredProcedureParameter(int position,
                                                          @Nonnull Class<?> type,
                                                          @Nonnull ParameterMode mode);

    /**
     * Register a named parameter.
     * All parameters must be registered.
     * @param parameterName  name of the parameter as registered or
     *            specified in metadata
     * @param type  type of the parameter
     * @param mode  parameter mode 
     * @return the same query instance
     */
    @Nonnull
    StoredProcedureQuery registerStoredProcedureParameter(@Nonnull String parameterName,
                                                          @Nonnull Class<?> type,
                                                          @Nonnull ParameterMode mode);

    /**
     * Retrieve a value passed back from the procedure
     * through an {@code INOUT} or {@code OUT} parameter.
     * For portability, all results corresponding to result sets
     * and update counts must be retrieved before the values of 
     * output parameters.
     * @param position  parameter position
     * @return the result that is passed back through the parameter
     * @throws IllegalArgumentException if the position does
     *         not correspond to a parameter of the query or is
     *         not an {@code INOUT} or {@code OUT} parameter
     */
    Object getOutputParameterValue(int position);

    /**
     * Retrieve a value passed back from the procedure
     * through an {@code INOUT} or {@code OUT} parameter.
     * For portability, all results corresponding to result sets
     * and update counts must be retrieved before the values of 
     * output parameters.
     *
     * @param parameterName The name of the parameter as registered
     *                      or specified in metadata
     * @return the result that is passed back through the parameter
     * @throws IllegalArgumentException if the parameter name does
     *         not correspond to a parameter of the query or is
     *         not an {@code INOUT} or {@code OUT} parameter
     */
    Object getOutputParameterValue(@Nonnull String parameterName);

    /**
     * Retrieve a value passed back from the procedure
     * through an {@code INOUT} or {@code OUT} parameter.
     * For portability, all results corresponding to result sets
     * and update counts must be retrieved before the values of
     * output parameters.
     *
     * @param parameter The parameter object
     * @param <T> the parameter type
     * @return the result that is passed back through the parameter
     * @throws IllegalArgumentException if the parameter name does
     *         not correspond to a parameter of the query or is
     *         not an {@code INOUT} or {@code OUT} parameter
     * @since 4.0
     */
    <T> T getOutputParameterValue(@Nonnull Parameter<T> parameter);

    /**
     * Return true if the first result corresponds to a result set,
     * and false if it is an update count or if there are no results
     * other than through {@code INOUT} and {@code OUT} parameters,
     * if any.
     *
     * @return {@code true} if the first result is a result set
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds 
     *         the query timeout value set and the transaction
     *         is rolled back
     */
    boolean execute();

    /**
     * Return the update count or {@code -1} if there is no pending
     * result or if the first result is not an update count. The
     * provider calls {@link #execute} if necessary.
     *
     * @return the update count or {@code -1} if there is no pending
     *         result or if the next result is not an update count.
     * @throws TransactionRequiredException if there is no transaction
     *         and the provider does not allow the stored procedure
     *         to be executed outside a transaction
     * @throws QueryTimeoutException if the statement execution 
     *         exceeds the query timeout value set and only
     *         the statement is rolled back
     * @throws PersistenceException if the query execution exceeds 
     *         the query timeout value set and the transaction
     *         is rolled back
     */
    @Override @SuppressWarnings("removal")
    int executeUpdate();

    /**
     * Retrieve the list of results from the next result set.
     * The provider calls {@link #execute} if necessary.
     * A {@code REF_CURSOR} result set, if any, is retrieved
     * in the order the {@code REF_CURSOR} parameter was 
     * registered with the query.
     *
     * @return a list of the results or null if the next item is not
     *         a result set
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds 
     *         the query timeout value set and the transaction
     *         is rolled back
     * @deprecated This method returns a raw {@code List}.
     *             Use {@link #getResultList(Class)} instead.
     */
    @Override @SuppressWarnings({"rawtypes", "removal"})
    @Deprecated(since = "4.0", forRemoval = true)
    @Nullable
    List getResultList();

    /**
     * Retrieve a single result from the next result set.
     * The provider calls {@link #execute} if necessary.
     * A {@code REF_CURSOR} result set, if any, is retrieved
     * in the order the {@code REF_CURSOR} parameter was
     * registered with the query.
     *
     * @return the result or null if the next item is not a result set
     * @throws NoResultException if there is no result in the next
     *         result set
     * @throws NonUniqueResultException if more than one result
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds 
     *         the query timeout value set and the transaction
     *         is rolled back
     */
    @Override @SuppressWarnings("removal")
    @Nullable
    Object getSingleResult();

    /**
     * Retrieve a single result from the next result set.
     * The provider calls {@link #execute} if necessary.
     * A {@code REF_CURSOR} result set, if any, is retrieved in the
     * order the {@code REF_CURSOR} parameter was registered with
     * the query.
     *
     * @return the result or null if the next item is not a result
     *         set or if there is no result in the next result set
     * @throws NonUniqueResultException if more than one result
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds
     *         the query timeout value set and the transaction
     *         is rolled back
     */
    @Override @SuppressWarnings("removal")
    @Nullable
    Object getSingleResultOrNull();

    /**
     * Retrieve the list of results from the next result set, returning
     * instances of the given result class, which overrides any result
     * class already specified. The provider calls {@link #execute} if
     * necessary. A {@code REF_CURSOR} result set, if any, is retrieved
     * in the order the {@code REF_CURSOR} parameter was registered with
     * the query.
     * <p>Either:
     * <ul>
     * <li>the result class is an entity class and is interpreted as a
     *     managed {@linkplain EntityResult entity result} with implicit
     *     field mappings determined by the names of the columns in the
     *     result set and the object/relational mapping of the entity,
     * <li>the result class is the class of a {@linkplain Basic basic}
     *     type and the result set must have a single column which is
     *     interpreted as a {@linkplain ColumnResult scalar result},
     * <li>the result class is a non-abstract class or record type
     *     with a constructor with the same number of parameters as the
     *     result set has columns, and is interpreted as a
     *     {@linkplain ConstructorResult constructor result} including
     *     all the columns of the result set, or
     * <li>the result class is {@code Object[].class} and each query
     *     result is packaged in an array of type {@code Object[]},
     *     with the array elements corresponding by position with the
     *     columns of the select list and column values obtained
     *     according to the default type mappings defined by the JDBC
     *     specification.
     * </ul>
     *
     * @param resultClass The type of the query result
     * @param <R> the query result type
     * @return a list of the results or null if the next item is not
     *         a result set
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds
     *         the query timeout value set and the transaction
     *         is rolled back
     * @since 4.0
     */
    @Nullable
    <R> List<R> getResultList(@Nonnull Class<R> resultClass);

    /**
     * Retrieve the list of results from the next result set, specifying
     * a {@linkplain ResultSetMapping result set mapping} which overrides
     * any mapping or result class already specified. The provider calls
     * {@link #execute} if necessary. A {@code REF_CURSOR} result set,
     * if any, is retrieved in the order the {@code REF_CURSOR} parameter
     * was registered with the query.
     *
     * @param mapping The result set mapping to apply to the results
     * @param <R> the query result type
     * @return a list of the results or null if the next item is not a
     *         result set
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds
     *         the query timeout value set and the transaction
     *         is rolled back
     * @since 4.0
     */
    @Nullable
    <R> List<R> getResultList(@Nonnull ResultSetMapping<R> mapping);

    /**
     * Retrieve a single result from the next result set, returning
     * instances of the given result class, which overrides any result
     * class already specified. The provider calls {@link #execute} if
     * necessary. A {@code REF_CURSOR} result set, if any, is retrieved
     * in the order the {@code REF_CURSOR} parameter was registered with
     * the query.
     * <p>Either:
     * <ul>
     * <li>the result class is an entity class and is interpreted as a
     *     managed {@linkplain EntityResult entity result} with implicit
     *     field mappings determined by the names of the columns in the
     *     result set and the object/relational mapping of the entity,
     * <li>the result class is the class of a {@linkplain Basic basic}
     *     type and the result set must have a single column which is
     *     interpreted as a {@linkplain ColumnResult scalar result},
     * <li>the result class is a non-abstract class or record type
     *     with a constructor with the same number of parameters as the
     *     result set has columns, and is interpreted as a
     *     {@linkplain ConstructorResult constructor result} including
     *     all the columns of the result set, or
     * <li>the result class is {@code Object[].class} and each query
     *     result is packaged in an array of type {@code Object[]},
     *     with the array elements corresponding by position with the
     *     columns of the select list and column values obtained
     *     according to the default type mappings defined by the JDBC
     *     specification.
     * </ul>
     *
     * @param resultClass The type of the query result
     * @param <R> the query result type
     * @return the result or null if the next item is not a result set
     * @throws NoResultException if there is no result in the next
     *         result set
     * @throws NonUniqueResultException if more than one result
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds
     *         the query timeout value set and the transaction
     *         is rolled back
     * @since 4.0
     */
    @Nullable
    <R> R getSingleResult(@Nonnull Class<R> resultClass);

    /**
     * Retrieve a single result from the next result set, specifying a
     * {@linkplain ResultSetMapping result set mapping} which overrides
     * any mapping or result class already specified. The provider calls
     * {@link #execute} if necessary. A {@code REF_CURSOR} result set,
     * if any, is retrieved in the order the {@code REF_CURSOR} parameter
     * was registered with the query.
     *
     * @param mapping The result set mapping to apply to the results
     * @param <R> the query result type
     * @return the result or null if the next item is not a result set
     * @throws NoResultException if there is no result in the next
     *         result set
     * @throws NonUniqueResultException if more than one result
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds
     *         the query timeout value set and the transaction
     *         is rolled back
     * @since 4.0
     */
    @Nullable
    <R> R getSingleResult(@Nonnull ResultSetMapping<R> mapping);

    /**
     * Retrieve a single result from the next result set, returning
     * instances of the given result class, which overrides any result
     * class already specified. The provider calls {@link #execute} if
     * necessary. A {@code REF_CURSOR} result set, if any, is retrieved
     * in the order the {@code REF_CURSOR} parameter was registered with
     * the query.
     * <p>Either:
     * <ul>
     * <li>the result class is an entity class and is interpreted as a
     *     managed {@linkplain EntityResult entity result} with implicit
     *     field mappings determined by the names of the columns in the
     *     result set and the object/relational mapping of the entity,
     * <li>the result class is the class of a {@linkplain Basic basic}
     *     type and the result set must have a single column which is
     *     interpreted as a {@linkplain ColumnResult scalar result},
     * <li>the result class must be a non-abstract class or record type
     *     with a constructor with the same number of parameters as the
     *     result set has columns, and is interpreted as a
     *     {@linkplain ConstructorResult constructor result} including
     *     all the columns of the result set, or
     * <li>the result class is {@code Object[].class} and each query
     *     result is packaged in an array of type {@code Object[]},
     *     with the array elements corresponding by position with the
     *     columns of the select list and column values obtained
     *     according to the default type mappings defined by the JDBC
     *     specification.
     * </ul>
     *
     * @param resultClass The type of the query result
     * @param <R> the query result type
     * @return the result or null if the next item is not a result set
     *         or if there is no result in the next result set
     * @throws NonUniqueResultException if more than one result
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds
     *         the query timeout value set and the transaction
     *         is rolled back
     * @since 4.0
     */
    @Nullable
    <R> R getSingleResultOrNull(@Nonnull Class<R> resultClass);

    /**
     * Retrieve a single result from the next result set, specifying a
     * {@linkplain ResultSetMapping result set mapping} which overrides
     * any mapping or result class already specified. The provider calls
     * {@link #execute} if necessary. A {@code REF_CURSOR} result set,
     * if any, is retrieved in the order the {@code REF_CURSOR} parameter
     * was registered with the query.
     * <p>Either:
     * <ul>
     * <li>the result class is an entity class and is interpreted as a
     *     managed {@linkplain EntityResult entity result} with implicit
     *     field mappings determined by the names of the columns in the
     *     result set and the object/relational mapping of the entity,
     * <li>the result class is the class of a {@linkplain Basic basic}
     *     type and the result set must have a single column which is
     *     interpreted as a {@linkplain ColumnResult scalar result}, or
     * <li>the result class must be a non-abstract class or record type
     *     with a constructor with the same number of parameters as the
     *     result set has columns, and is interpreted as a
     *     {@linkplain ConstructorResult constructor result} including
     *     all the columns of the result set.
     * </ul>
     *
     * @param mapping The result set mapping to apply to the results
     * @param <R> the query result type
     * @return the result or null if the next item is not a result set
     *         or if there is no result in the next result set
     * @throws NonUniqueResultException if more than one result
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds
     *         the query timeout value set and the transaction
     *         is rolled back
     * @since 4.0
     */
    @Nullable
    <R> R getSingleResultOrNull(@Nonnull ResultSetMapping<R> mapping);

    /**
     * Return true if the next result corresponds to a result set,
     * and false if it is an update count or if there are no results
     * other than through {@code INOUT} and {@code OUT} parameters,
     * if any.
     *
     * @return {@code true} if the next result is a result set
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds 
     *         the query timeout value set and the transaction
     *         is rolled back
     */
    boolean hasMoreResults();

    /**
     * Return the update count or {@code -1} if there is no pending
     * result or if the next result is not an update count.
     *
     * @return the update count or {@code -1} if there is no pending
     *         result or if the next result is not an update count
     * @throws QueryTimeoutException if the query execution exceeds
     *         the query timeout value set and only the statement is
     *         rolled back
     * @throws PersistenceException if the query execution exceeds 
     *         the query timeout value set and the transaction
     *         is rolled back
     */
    int getUpdateCount();

    /**
     * Immediately destroy all resources associated with this query.
     * If the client does not call this method before the end of the
     * current transaction, the behavior is undefined. A provider
     * might release resources when all query results are exhausted,
     * at the end of the current transaction, or when the entity
     * manager or entity agent is closed.
     * <p>After invocation of {@code close()}, every method of the
     * {@code StoredProcedureQuery} throws {@code IllegalStateException}.
     *
     * @since 4.0
     */
    @Override
    void close();

    /**
     * Specify an {@linkplain Option option} influencing execution
     * of this stored procedure, overwriting any existing option of
     * the same type.
     *
     * @param option the option
     * @return the same statement instance
     * @since 4.0
     */
    @Nonnull
    StoredProcedureQuery addOption(@Nonnull Option option);

    /**
     * Get the {@linkplain Option options} influencing execution of
     * this stored procedure. The returned set includes options set
     * via {@link #addOption}, along with options specified via
     * {@link #setTimeout} or {@link #setQueryFlushMode}. Mutation of
     * the returned set does not affect the options of the stored
     * procedure.
     *
     * @return the options for this stored procedure
     * @since 4.0
     */
    @Nonnull
    Set<Option> getOptions();

    /**
     * An option influencing execution of a stored procedure. This
     * provides a more type safe alternative to the use of
     * {@linkplain #setHint hints}.
     *
     * <p>This interface may be implemented by custom provider-specific
     * options which extend the options defined by the specification.
     *
     * @see QueryFlushMode
     * @see Timeout
     *
     * @since 4.0
     */
    interface Option {
    }
}
