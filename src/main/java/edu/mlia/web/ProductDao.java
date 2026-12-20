package edu.mlia.web;
import org.hibernate.Session;
import java.util.List;

class ProductDao extends Dao<Product> {
    ProductDao() { super(Product.class); }
    List<Product> keyword(Session session,String keyword) {
        String literal=keyword.replace("!","!!").replace("%","!%").replace("_","!_");
        return session.createSelectionQuery("""
                from Product p where lower(p.name) like lower(:pattern) escape '!'
                or lower(p.sku)=lower(:exact) order by p.id
                """,Product.class).setParameter("pattern","%"+literal+"%").setParameter("exact",keyword).getResultList();
    }
}
