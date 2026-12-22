/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package Repository;

import java.io.Serializable;
import java.util.List;

public interface Repository<T extends Serializable> {

    void saveAll(List<T> data);

    List<T> findAll();

    void add(T object);

    void delete(T object);

    void clear();
}
