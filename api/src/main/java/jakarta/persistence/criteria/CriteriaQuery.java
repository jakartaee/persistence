/*
 * Copyright (c) 2008, 2023 Oracle and/or its affiliates. All rights reserved.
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
//     Gavin King      - 3.2
//     Linda DeMichiel - 2.1
//     Linda DeMichiel - 2.0

package jakarta.persistence.criteria;

import jakarta.annotation.Nonnull;
import jakarta.persistence.EntityHandler;
import jakarta.persistence.Tuple;
import jakarta.persistence.TypedQuery;

import java.util.List;

/**
 * The {@code CriteriaQuery} interface defines functionality that
 * is specific to top-level queries.
 * <ul>
 *     <li>{@link #from(Class)} specifies a root entity,
 *     <li>{@link #select(Selection)} specifies a selection,
 *     <li>{@link #where(Expression)} specifies restriction,
 *     <li>{@link #groupBy(Expression...)} specifies grouping,
 *     <li>{@link #having(Expression)} specifies group restriction,
 *         and
 *     <li>{@link #orderBy(Order...)} specifies ordering.
 * </ul>
 * <p>
 * Every query has a {@linkplain Root root entity}, which must be
 * explicitly specified by calling {@link #from}. Every other
 * operation is optional. If:
 * <ul>
 * <li>neither {@link #select} nor {@link #multiselect} has been
 *     invoked on a query,
 * <li>the query has exactly one root entity {@code E}, and
 * <li>the result type of the query is {@code E} or {@code Object},
 * </ul>
 * then the query is interpreted as if {@link #select} had been
 * called with the {@link Root} representing the root entity
 * {@code E}. Otherwise, a portable application program must
 * explicitly specify the selection list.
 * <p>
 * For example, this criteria query selects {@code Book} entities
 * whose title matches a given pattern:
 * {@snippet :
 * var builder = factory.getCriteriaBuilder();
 * var query = builder.createQuery(Book.class);
 * var book = query.from(Book.class);
 *
 * query.select(book)
 *      .where(book.get(Book_.title).like(titlePattern))
 *      .orderBy(book.get(Book_.title).asc());
 *
 * var books = agent.createQuery(query).getResultList();
 * }
 *
 * @since 2.0
 */
public interface CriteriaQuery<T> extends AbstractQuery<T>, CriteriaSelect<T> {
	
    /**
     * Specify the item that is to be returned in the query result,
     * replacing the previously specified selection or compound
     * selection, if any.
     * {@snippet :
     * var states = builder.createQuery(String.class);
     * var order = states.from(Order.class);
     * states.where(order.get(Order_.number).equalTo(orderNumber));
     * states.select(order.get(Order_.shippingAddress).get(Address_.state));
     * }
     *
     * <p> A compound selection may be obtained by calling one
     * of the methods of {@link CriteriaBuilder} which returns
     * {@link CompoundSelection}.
     * {@snippet :
     * var items = builder.createQuery(ItemSummary.class);
     * var item = products.from(Item.class);
     * var product = item.join(Item_.product);
     * items.where(item.get(Item_.order).get(Order_.number).equalTo(orderNumber));
     * items.select(builder.construct(ItemSummary.class,
     *                                product.get(Product_.description),
     *                                product.get(Product_.price),
     *                                item.get(Item_.quantity)));
     *}
     *
     * @param selection  selection specifying the item that is
     *                   to be returned in the query result
     * @return the modified query
     * @throws IllegalArgumentException if the selection is
     *         a compound selection and more than one selection
     *         item has the same assigned alias
     *
     * @apiNote When a {@link Path#get(String)} or
     * {@link From#join(String)} is used to obtain the select item,
     * the caller might need to explicitly specify the type argument.
     * {@snippet :
     * var states = builder.createQuery(String.class);
     * var order = states.from(Order.class);
     * states.where(order.get("number").equalTo(orderNumber));
     * states.select(order.get("shippingAddress").<String>get("state"));
     * }
     *
     * @see CriteriaBuilder#construct(Class, Selection...)
     * @see CriteriaBuilder#tuple(Selection...)
     * @see CriteriaBuilder#array(Selection...)
     */
    @Nonnull
    CriteriaQuery<T> select(@Nonnull Selection<? extends T> selection);

    /**
     * Specify the selection items that are to be returned in the query result.
     * Replaces the previously specified selection(s), if any.
     *
     * <p> The type of the result of the query execution depends on the specification
     * of the type of the criteria query object created as well as the arguments
     * to the {@code multiselect} method.
     *
     * <p> An argument to the multiselect method must not be a tuple- or array-valued
     * compound selection item.
     *
     * <p>The semantics of this method are as follows: 
     * <ul> 
     * <li> 
     * If the type of the criteria query is {@code CriteriaQuery<Tuple>}, that is,
     * a criteria query object created by either the {@code createTupleQuery}
     * method or by passing a {@link Tuple} class argument to the {@code createQuery}
     * method, a {@link Tuple} object corresponding to the arguments of the
     * {@code multiselect} method, in the specified order, will be instantiated and
     * returned for each row that results from the query execution.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<X>} for some
     * user-defined class X, that is, a criteria query object created by passing a
     * X class argument to the {@code createQuery} method, the arguments to the
     * {@code multiselect} method will be passed to the X constructor and an
     * instance of type X will be returned for each row.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<X[]>}
     * for some class X, an instance of type {@code X[]} will be returned for each row.
     * The elements of the array will correspond to the arguments of the
     * {@code multiselect} method, in the specified order.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<Object>}
     * or if the criteria query was created without specifying a type, and only a single
     * argument is passed to the {@code multiselect} method, an instance of type
     * {@code Object} will be returned for each row.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<Object>}
     * or if the criteria query was created without specifying a type, and more than one
     * argument is passed to the {@code multiselect} method, an instance of type
     * {@code Object[]} will be instantiated and returned for each row.  The elements of
     * the array will correspond to the arguments to the {@code multiselect} method, in
     * the specified order.
     * </ul>
     *
     * @param selections  selection items corresponding to the
     *                    results to be returned by the query
     * @return the modified query
     * @throws IllegalArgumentException if a selection item is
     *         not valid or if more than one selection item has
     *         the same assigned alias
     *
     * @deprecated Since this method is not typesafe, the use of
     * {@link CriteriaBuilder#array} or {@link CriteriaBuilder#tuple}
     * with {@link #select} is strongly preferred.
     */
    @Deprecated(since = "3.2")
    @Nonnull
    CriteriaQuery<T> multiselect(@Nonnull Selection<?>... selections);


    /**
     * Specify the selection items that are to be returned in the query result.
     * Replaces the previously specified selection(s), if any.
     *
     * <p> The type of the result of the query execution depends on the specification
     * of the type of the criteria query object created as well as the argument to the
     * {@code multiselect} method. An element of the list passed to the {@code multiselect}
     * method must not be a tuple- or array-valued compound selection item.
     *
     * <p> The semantics of this method are as follows:
     * <ul>
     * <li> If the type of the criteria query is {@code CriteriaQuery<Tuple>}, that is,
     * a criteria query object created by either the {@code createTupleQuery} method or
     * by passing a {@link Tuple} class argument to the {@code createQuery} method, a
     * {@code Tuple} object corresponding to the elements of the list passed to the
     * {@code multiselect} method, in the specified order, will be instantiated and
     * returned for each row that results from the query execution.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<X>} for some
     * user-defined class X, that is, a criteria query object created by passing a X
     * class argument to the {@code createQuery} method, the elements of the list
     * passed to the {@code multiselect} method will be passed to the X constructor
     * and an instance of type X will be returned for each row.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<X[]>}
     * for some class X, an instance of type {@code X[]} will be returned for
     * each row. The elements of the array will correspond to the elements of
     * the list passed to the {@code multiselect} method, in the specified order.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<Object>}
     * or if the criteria query was created without specifying a type, and the list
     * passed to the {@code multiselect} method contains only a single element, an
     * instance of type {@code Object} will be returned for each row.
     *
     * <li> If the type of the criteria query is {@code CriteriaQuery<Object>}
     * or if the criteria query was created without specifying a type, and the list
     * passed to the {@code multiselect} method contains more than one element, an
     * instance of type {@code Object[]} will be instantiated and returned for each row.
     * The elements of the array will correspond to the elements of the list passed to
     * the {@code multiselect} method, in the specified order.
     * </ul>
     *
     * @param selectionList  list of selection items corresponding
     *                       to the results to be returned by the
     *                       query
     * @return the modified query
     * @throws IllegalArgumentException if a selection item is
     *         not valid or if more than one selection item has
     *         the same assigned alias
     *
     * @deprecated Since this method is not typesafe, the use of
     * {@link CriteriaBuilder#array} or {@link CriteriaBuilder#tuple}
     * with {@link #select} is strongly preferred.
     */
    @Deprecated(since = "3.2")
    @Nonnull
    CriteriaQuery<T> multiselect(@Nonnull List<Selection<?>> selectionList);

    /**
     * Modify the query to restrict the query result according
     * to the specified boolean expression.
     * Replaces the previously added restriction(s), if any.
     * This method only overrides the return type of the 
     * corresponding {@code AbstractQuery} method.
     * @param restriction  a simple or compound boolean expression
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> where(@Nonnull Expression<Boolean> restriction);

    /**
     * Modify the query to restrict the query result according 
     * to the conjunction of the specified restriction predicates.
     * Replaces the previously added restriction(s), if any.
     * If no restrictions are specified, any previously added
     * restrictions are simply removed.
     * This method only overrides the return type of the 
     * corresponding {@code AbstractQuery} method.
     * @param restrictions  zero or more restriction predicates
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> where(@Nonnull BooleanExpression... restrictions);

    /**
     * Modify the query to restrict the query result according
     * to the conjunction of the specified restriction predicates.
     * Replaces the previously added restriction(s), if any.
     * If no restrictions are specified, any previously added
     * restrictions are simply removed.
     * This method only overrides the return type of the
     * corresponding {@code AbstractQuery} method.
     * @param restrictions  a list of zero or more restriction predicates
     * @return the modified query
     * @since 3.2
     */
    @Nonnull
    CriteriaQuery<T> where(@Nonnull List<? extends Expression<Boolean>> restrictions);

    /**
     * Specify the expressions that are used to form groups over
     * the query results.
     * Replaces the previous specified grouping expressions, if any.
     * If no grouping expressions are specified, any previously 
     * added grouping expressions are simply removed.
     * This method only overrides the return type of the 
     * corresponding {@code AbstractQuery} method.
     * @param grouping  zero or more grouping expressions
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> groupBy(@Nonnull Expression<?>... grouping);

    /**
     * Specify the expressions that are used to form groups over
     * the query results.
     * Replaces the previous specified grouping expressions, if any.
     * If no grouping expressions are specified, any previously 
     * added grouping expressions are simply removed.
     * This method only overrides the return type of the 
     * corresponding {@code AbstractQuery} method.
     * @param grouping  list of zero or more grouping expressions
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> groupBy(@Nonnull List<Expression<?>> grouping);

    /**
     * Specify a restriction over the groups of the query.
     * Replaces the previous having restriction(s), if any.
     * This method only overrides the return type of the 
     * corresponding {@code AbstractQuery} method.
     * @param restriction  a simple or compound boolean expression
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> having(@Nonnull Expression<Boolean> restriction);

    /**
     * Specify restrictions over the groups of the query
     * according the conjunction of the specified restriction 
     * predicates.
     * Replaces the previously added having restriction(s), if any.
     * If no restrictions are specified, any previously added
     * restrictions are simply removed.
     * This method only overrides the return type of the 
     * corresponding {@code AbstractQuery} method.
     * @param restrictions  zero or more restriction predicates
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> having(@Nonnull BooleanExpression... restrictions);

    /**
     * Specify restrictions over the groups of the query
     * according the conjunction of the specified restriction
     * predicates.
     * Replaces the previously added having restriction(s), if any.
     * If no restrictions are specified, any previously added
     * restrictions are simply removed.
     * This method only overrides the return type of the
     * corresponding {@code AbstractQuery} method.
     * @param restrictions  a list of zero or more restriction predicates
     * @return the modified query
     * @since 3.2
     */
    @Nonnull
    CriteriaQuery<T> having(@Nonnull List<? extends Expression<Boolean>> restrictions);

    /**
     * Specify the ordering expressions that are used to
     * order the query results.
     * Replaces the previous ordering expressions, if any.
     * If no ordering expressions are specified, the previous
     * ordering, if any, is simply removed, and results will
     * be returned in no particular order.
     * The left-to-right sequence of the ordering expressions
     * determines the precedence, whereby the leftmost has the
     * highest precedence.
     * @param o  zero or more ordering expressions
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> orderBy(@Nonnull Order... o);

    /**
     * Specify the ordering expressions that are used to
     * order the query results.
     * Replaces the previous ordering expressions, if any.
     * If no ordering expressions are specified, the previous
     * ordering, if any, is simply removed, and results will
     * be returned in no particular order.
     * The order of the ordering expressions in the list
     * determines the precedence, whereby the first element in
     * the list has the highest precedence.
     * @param o  list of zero or more ordering expressions
     * @return the modified query
     */
    @Nonnull
    CriteriaQuery<T> orderBy(@Nonnull List<Order> o);

    /**
     * Specify whether duplicate query results are eliminated.
     * A true value will cause duplicates to be eliminated.
     * A false value will cause duplicates to be retained.
     * If distinct has not been specified, duplicate results must
     * be retained.
     * This method only overrides the return type of the 
     * corresponding {@code AbstractQuery} method.
     * @param distinct  boolean value specifying whether duplicate
     *        results must be eliminated from the query result or
     *        whether they must be retained
     * @return the modified query.
     */
    @Nonnull
    CriteriaQuery<T> distinct(boolean distinct);
    
    /**
     * Return the ordering expressions in order of precedence.
     * Returns empty list if no ordering expressions have been
     * specified.
     * Modifications to the list do not affect the query.
     * @return the list of ordering expressions
     */
    @Nonnull
    List<Order> getOrderList();

    /**
     * Create an instance of {@link TypedQuery} for executing this
     * criteria query in the given {@link EntityHandler}. This
     * method is equivalent to {@code handler.createQuery(this)},
     * and allows a query to be created, customized, and executed
     * in one expression. For example:
     * {@snippet :
     * List<Book> books =
     *         em.getCriteriaBuilder()
     *           .createQuery(Book.class, (q, book) ->
     *                   q.where(book.get(Book_.title).like(pattern))
     *                    .orderBy(book.get(Book_.title).asc()))
     *           .executeIn(em)
     *           .getResultList();
     * }
     *
     * @param handler The entity manager or entity agent in which
     *                the query is executed
     * @return An instance of {@link TypedQuery} which may be used
     *         to execute this query
     * @throws IllegalArgumentException if this criteria query is
     *         found to be invalid
     * @see EntityHandler#createQuery(CriteriaSelect)
     * @since 4.0
     */
    @Nonnull
    default TypedQuery<T> executeIn(@Nonnull EntityHandler handler) {
        return handler.createQuery(this);
    }
}
