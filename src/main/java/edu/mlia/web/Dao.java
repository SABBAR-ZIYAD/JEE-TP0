package edu.mlia.web;

import java.util.List;
import java.util.Optional;
import org.hibernate.Session;

class Dao<T> {
    private final Class<T> type;

    Dao(Class<T> type) { this.type=type; }

    List<T> list(Session session) {
        var cb=session.getCriteriaBuilder();
        var query=cb.createQuery(type);
        var row=query.from(type);
        query.select(row).orderBy(cb.asc(row.get("id")));
        return session.createQuery(query).getResultList();
    }

    Optional<T> get(Session session,long id) { return Optional.ofNullable(session.find(type,id)); }

    void save(Session session,T item) { session.persist(item); }

    boolean delete(Session session,long id) {
        var item=get(session,id);
        item.ifPresent(session::remove);
        return item.isPresent();
    }
}
