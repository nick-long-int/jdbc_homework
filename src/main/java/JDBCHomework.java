import java.sql.*;

public class JDBCHomework {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://localhost:13000/organizations";
        String user = "postgres";
        String password = "12345";

        try(Connection connection = DriverManager.getConnection(url, user, password))
        {
            Statement statement = connection.createStatement();
            String select = """
                    SELECT COUNT(*) AS cnt FROM contractors;
                    """;
            ResultSet resultSet = statement.executeQuery(select);
            System.out.println("SELECT TASK:");
            while (resultSet.next()) {
                System.out.printf("Кол-во контрагентов: %d", resultSet.getInt("cnt"));
            }

            String selectGroupBy = """
                    SELECT o.name AS type, COUNT(c.name)  AS count, SUM(ct.payment) AS sum FROM contractors c
                    JOIN okved o ON c.okved_fk = o.id
                    JOIN contracts ct ON ct.contractor_fk = c.id
                    GROUP BY o.name, ct.status_fk
                    HAVING ct.status_fk = 1;
                    """;
            resultSet = statement.executeQuery(selectGroupBy);
            System.out.println("\n\nGROUP BY TASK:");
            while (resultSet.next()){
                System.out.printf("Тип юридического лица: %s" +
                        "\tКоличество юр.лиц данного типа: %d" +
                        "\tСумма выполненных контрактов: %.2f\n",
                        resultSet.getString("type"),
                        resultSet.getInt("count"),
                        resultSet.getFloat("sum"));
            }

            String tableAllContractors = """
                    SELECT c.name, o.name, i.city, i.street, i.house, 
                    c.current_account, i.email, i.phone
                    FROM contractors c
                    JOIN info_organizations i ON c.info_org_fk = i.id
                    JOIN okved o ON c.okved_fk = o.id; 
                    """;

            resultSet = statement.executeQuery(tableAllContractors);
            System.out.println("\n\nPRINT ALL CONTRACTORS:");
            while(resultSet.next()){
                StringBuilder builder = new StringBuilder();
                for (int i = 1; i < 9; i++){
                    if (i == 8) {
                        builder.append(resultSet.getString(i));
                    } else {
                        builder.append(resultSet.getString(i));
                        builder.append(" / ");
                    }
                }
                System.out.println(builder);
            }

            statement.close();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
