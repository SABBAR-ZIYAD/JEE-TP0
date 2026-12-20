package edu.mlia.web;
import org.hibernate.Session;
import java.util.List;

class UserDao extends Dao<User> {
    UserDao() { super(User.class); }
    List<User> byEmail(Session session,String email) {
        return session.createSelectionQuery("from User u where lower(u.email)=lower(:value)",User.class)
                .setParameter("value",email).getResultList();
    }
}
