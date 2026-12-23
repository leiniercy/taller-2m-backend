/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package tallerM2.tallerM2.services.servicesImpl;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tallerM2.tallerM2.dto.product.ProductCreateRequest;
import tallerM2.tallerM2.dto.product.ProductResponse;
import tallerM2.tallerM2.exceptions.custom.BadRequest;
import tallerM2.tallerM2.exceptions.custom.Conflict;
import tallerM2.tallerM2.exceptions.custom.ValueNotFound;
import tallerM2.tallerM2.model.*;

import tallerM2.tallerM2.services.IProductService;
import tallerM2.tallerM2.utils.Util;
import tallerM2.tallerM2.repository.ProductRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import tallerM2.tallerM2.utils.MinioAdapter;

/**
 * @author Admin
 */
@Service
public class ProductService implements IProductService {

    @Autowired
    ProductRepository productRepository;
    @Autowired
    FileService fileService;
    @Autowired
    MinioAdapter minioAdapter;
    @PersistenceContext
    public EntityManager em;

    /**
     * METODO PARA VERIFICAR SI EL OBJETO EXISTE, PREGUNTANDO POR EL ID
     *
     * @param id no debe ser vacio {@literal null}.
     * @return ProductResponse
     */
    @Override
    public ProductResponse findById(Long id) throws ValueNotFound, BadRequest {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ValueNotFound("Product not found"));
        return ProductResponse.fromEntity(product);
    }

    /**
     * METODO QUE DEVUELVE UNA LISTA CON TODOS LOS OBJETOS DE UN MISMO TIPO
     * ESPECIFICADO PREVIAMENTE
     *
     * @return Page<ProductResponse> devuelve un listado general de todos los productos paginados
     */
    @Override
    public Page<ProductResponse> findAll(String taller, Pageable pageable) {
        return productRepository.findByTaller(taller, pageable)
                .map(product -> ProductResponse.fromEntity(product));
    }

    /**
     * METODO QUE DEVUELVE UNA LISTA CON TODOS LOS OBJETOS DE UN MISMO TIPO
     * ESPECIFICADO PREVIAMENTE ORDENADOS POR NOMBRE
     *
     * @return Page<ProductResponse> devuelve un listado de productos que no son reloj,
     * movil, cargador
     */
    @Override
    public Page<ProductResponse> findAllAccesorios(String taller, Pageable pageable) {
        return productRepository.findCantGreaterThanZeroByTaller(taller, pageable)
                .map(product -> ProductResponse.fromEntity(product));
    }

    /**
     * METODO QUE DEVUELVE UNA LISTA ORDENADA ASCENDENTEMENTE CON TODOS LOS
     * OBJETOS DE UN MISMO TIPO ESPECIFICADO PREVIAMENTE
     *
     * @return List<ProductResponse>
     */
    @Override
    public List<ProductResponse> findAllByOrderByIdAsc() {
        return productRepository.findAllByOrderByIdAsc().stream()
                .map(ProductResponse::fromEntity)
                .toList();
    }

    /**
     * METODO QUE DEVUELVE UNA LISTA ORDENADA ASCENDENTEMENTE CON TODOS LOS
     * OBJETOS DE UN MISMO TIPO ESPECIFICADO PREVIAMENTE CUYAS CANTIDADES SON
     * MAYORES A 0
     *
     * @return Page<ProductResponse>
     */
    @Override
    public Page<ProductResponse> findAllCantThanCero(String taller, Pageable pageable) {
        return productRepository.findCantGreaterThanZeroByTaller(taller, pageable)
                .map(ProductResponse::fromEntity);
    }

    /**
     * PRIMERO SE VERIFICA QUE EL OBJETO NO EXISTA, Y LUEGO SE GURADA LA
     * INFORMACION
     *
     * @param files listado de imagenes del producto
     * @param request request con validación Bean Validation
     * @return ProductResponse
     */
    @Override
    public ProductResponse save(List<MultipartFile> files, ProductCreateRequest request) throws Conflict, BadRequest, IOException {
        String name = request.getName();
        int price = request.getPrice();
        int cant = request.getCant();
        String taller = request.getTaller();

        List<Product> products = em.createQuery("SELECT p FROM Product p "
                + "WHERE p.name LIKE :name "
                + "AND  p.cant = :cant "
                + "AND  p.price = :price "
                + "AND  p.taller = :taller")
                .setParameter("name", name)
                .setParameter("cant", cant)
                .setParameter("price", price)
                .setParameter("taller", taller)
                .setMaxResults(1)
                .getResultList();
        if (!products.isEmpty()) {
            throw new Conflict("This product is available");
        }

        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setCant(cant);
        product.setTaller(taller);

        Product pro = productRepository.save(product);
        //Asignacion de sus imagenes
        List<File> images = new LinkedList<>();
        for (MultipartFile file : files) {
            File f = new File();
            String nombreImagen = UUID.randomUUID().toString() + "-" + file.getOriginalFilename();
            minioAdapter.uploadFile(nombreImagen, file.getInputStream(), file.getSize());
            f.setName(nombreImagen);
            f.setUrl("http://localhost:8080/api/v1/product/image/" + f.getName());
            f.setProduct(pro);
            images.add(fileService.save(f));
        }
        pro.setFiles(images);
        return ProductResponse.fromEntity(pro);
    }

    /**
     * PRIMERO SE VERIFICA QUE EL OBJETO EXISTA, SE MAPEA SU NUEVA INFORMACION,
     * Y LUEGO SE GURADA LA INFORMACION
     *
     * @param files listado de imagenes del producto
     * @param request request con validación Bean Validation
     * @param id cant del producto a modificar
     * @return ProductResponse
     */
    @Override
    public ProductResponse update(List<MultipartFile> files, ProductCreateRequest request, Long id) throws ValueNotFound, BadRequest, IOException, Conflict {
        Product product = findById(id).toEntity(); // fromEntity is static, toEntity needs to be added

        //Listado de imagenes actual
        List<File> previousImages = product.getFiles();
        //Comprobando si no son las mismas imagenes
        boolean band = true;
        if (files.size() == product.getFiles().size()) {
            for (int i = 0; i < files.size() && band; i++) {
                if (!files.get(i).getOriginalFilename().equals(product.getFiles().get(i).getName())) {
                    band = false;
                }
            }
        } else {
            band = false;
        }

        Product pro = productRepository.save(product);
        if (!band) {
            //Actualizo el producto con la nueva lista de imagenes
            List<File> images = new LinkedList<>();
            for (MultipartFile file : files) {
                File f = new File();
                String nombreImagen = UUID.randomUUID().toString() + "-" + file.getOriginalFilename();
                minioAdapter.uploadFile(nombreImagen, file.getInputStream(), file.getSize());
                f.setName(nombreImagen);
                f.setUrl("http://localhost:8080/api/v1/product/image/" + f.getName());
                f.setProduct(pro);
                images.add(fileService.save(f));
            }
            pro.setFiles(images);

            //Eliminando todos las imagenes anteriores vinculadas a este producto
            for (File file : previousImages) {
                minioAdapter.deleteFile(file.getName());
                fileService.deleteById(file.getId());
            }
        }

        return ProductResponse.fromEntity(pro);
    }

    /**
     * METODO PARA ELIMINAR UN OBJETO POR SU IDENTIFICADOR
     *
     * @param a que se quiere eliminar
     * @return ProductResponse
     */
    @Override
    public ProductResponse delete(Product a) throws ValueNotFound, BadRequest {
        Product product = findById(a.getId()).toEntity();
        for (File file : product.getFiles()) {
            minioAdapter.deleteFile(file.getName());
        }
        productRepository.delete(a);
        return ProductResponse.fromEntity(product);
    }

    /**
     * METODO PARA ELIMINAR UN ACCESORIO.
     *
     * @param id
     * @return ProductResponse
     */
    @Override
    public ProductResponse deleteById(Long id) throws ValueNotFound, BadRequest {
        Product product = findById(id).toEntity();
        for (File file : product.getFiles()) {
            minioAdapter.deleteFile(file.getName());
        }
        productRepository.deleteById(id);
        return ProductResponse.fromEntity(product);
    }

    @Override
    public List<ProductResponse> deleteAll(List<ProductResponse> productResponses) throws ValueNotFound, BadRequest {
        List<Product> productEntities = productResponses.stream()
                .map(ProductResponse::toEntity)
                .collect(Collectors.toList());
        for (Product product : productEntities) {
            for (File file : product.getFiles()) {
                minioAdapter.deleteFile(file.getName());
            }
        }
        productRepository.deleteAll(productEntities);
        return findAllByOrderByIdAsc();
    }

    /**
     * METODO QUE DEVUELVE LA CANTIDAD DE OBJETOS QUE EXISTE
     *
     * @return long
     */
    @Override
    public long count(String taller) {
        Query query = em.createQuery("select coalesce(sum(p.cant),0) from Product p "
                        + "WHERE p.taller = :taller "
                        +"AND p.id NOT IN (SELECT c.id FROM Charger c) "
                        +"AND p.id NOT IN (SELECT m.id FROM Movile m) "
                        +"AND p.id NOT IN (SELECT r.id FROM Reloj r)")
                .setParameter("taller", taller);
        Long result = (Long) query.getSingleResult();
        return result != null ? result : 0;
    }
}