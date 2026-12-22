package poly.test;

import poly.dao.UserManager;

public class UserTest {
    public static void main(String[] args) {
        UserManager manager = new UserManager();
        manager.findAll();
        manager.findById();
        manager.create();
        manager.update();
        manager.findByEmailAndAdmin();
        manager.findPage3();
        manager.deleteById();
    }
}
