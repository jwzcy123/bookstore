package cn.edu.swu.auth;

import cn.edu.swu.db.ResulSetVisitor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class UserResultSetVisitor  implements ResulSetVisitor<User>
{
        @Override
        public List<User> visit(ResultSet rs) throws SQLException {
            List<User> users = new ArrayList<>();
            while(rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUser(rs.getString("name"));
                user.setPasswd(rs.getString("passwd"));
                user.setRole(rs.getString("role"));
                users.add(user);
            }
            return users;
        }
    }

