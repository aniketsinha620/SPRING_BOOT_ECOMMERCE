package com.ecommerce.project.service;

import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponse;
import com.ecommerce.project.repositories.CategoryRepository;
import com.ecommerce.project.repositories.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private FileService fileService;

    @Autowired
    private ModelMapper modelMapper;

    @Value("${project.image.path}")
    private String path;

    @Override
    public ProductDTO addProduct(Long categoryId, ProductDTO productDTO) {

        Product product=modelMapper.map(productDTO,Product.class);
        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Category","categoryId",categoryId));

        boolean isProductAlreadyRegistered=false;

        List<Product> productsUnderCatgeory=category.getProduct();

        for(Product ele : productsUnderCatgeory){
            if(ele.getProductName().equals(product.getProductName())){
                isProductAlreadyRegistered=true;
                break;
            }
        }

        if(isProductAlreadyRegistered){
            throw  new APIException("Product Already Registered");
        }

        product.setCategory(category);
        product.setImage("dafault.png");
        double specialPrice=product.getPrice()-
                ((product.getDiscount()*0.01)*product.getPrice());
        product.setSpecialPrice(specialPrice);
        Product savedProduct=productRepository.save(product);
        return modelMapper.map(savedProduct,ProductDTO.class);

    }

    @Override
    public ProductResponse getAllProduct(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sortByAndOrder=sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                :Sort.by(sortBy).descending();

        Pageable pageable= PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> productPage=productRepository.findAll(pageable);

        List<Product> products=productPage.getContent();
        if(products.isEmpty())
            throw new APIException("NO PRODUCT FOUND");

        List<ProductDTO> productDTO=products.stream()
                .map(product->modelMapper.map(product,ProductDTO.class))
                .toList();

        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDTO);
        productResponse.setTotalpages(productPage.getTotalPages());
        productResponse.setTotalElements(productPage.getTotalElements());
        productResponse.setPageSize(productPage.getSize());
        productResponse.setLastPage(productPage.isLast());
        productResponse.setPageNumber(productPage.getNumber());

        return productResponse;
    }

    @Override
    public ProductResponse getProductsByCategory
            (Integer pageNumber, Integer pageSize, String sortBy, String sortOrder, Long categoryId) {

        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()->
                        new ResourceNotFoundException("Category","categoryId",categoryId));

        Sort sort=sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                :Sort.by(sortBy).descending();

        Pageable pageable=PageRequest.of(pageNumber,pageSize,sort);
        Page<Product> paginatedProduct=productRepository.findByCategory(category,pageable);

        List<Product> products=paginatedProduct.getContent();

        List<ProductDTO> productDTO=products.stream()
                .map(ele->modelMapper.map(ele,ProductDTO.class))
                .toList();

        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDTO);
        productResponse.setTotalpages(paginatedProduct.getTotalPages());
        productResponse.setTotalElements(paginatedProduct.getTotalElements());
        productResponse.setPageSize(paginatedProduct.getSize());
        productResponse.setLastPage(paginatedProduct.isLast());
        productResponse.setPageNumber(paginatedProduct.getNumber());

        return productResponse;
    }

    @Override
    public ProductResponse getAllProductByKeyword
            (String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {

        Sort sort=sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                :Sort.by(sortBy).descending();

        Pageable pageable=PageRequest.of(pageNumber,pageSize,sort);
        Page<Product> paginatedProduct=productRepository.findByProductNameLikeIgnoreCase("%"+keyword+"%",pageable);

        List<Product> products=paginatedProduct.getContent();

        List<ProductDTO> productDTO=products.stream()
                .map(ele->modelMapper.map(ele,ProductDTO.class))
                .toList();

        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productDTO);
        productResponse.setTotalpages(paginatedProduct.getTotalPages());
        productResponse.setTotalElements(paginatedProduct.getTotalElements());
        productResponse.setPageSize(paginatedProduct.getSize());
        productResponse.setLastPage(paginatedProduct.isLast());
        productResponse.setPageNumber(paginatedProduct.getNumber());

        return productResponse;
    }


    @Override
    public ProductDTO editProduct(Long productId, ProductDTO productDTO) {

        Product product=modelMapper.map(productDTO,Product.class);
        Product registeredProduct=productRepository.findById(productId)
                .orElseThrow(()->  new ResourceNotFoundException("Product","productId",productId) );

        registeredProduct.setProductName(product.getProductName());
        registeredProduct.setDescription(product.getDescription());
        registeredProduct.setQuantity(product.getQuantity());
        registeredProduct.setDiscount(product.getDiscount());
        registeredProduct.setPrice(product.getPrice());
        double specialPrice=product.getPrice()-((product.getDiscount()*0.01)*product.getPrice());
        registeredProduct.setSpecialPrice(specialPrice);
        Product savedProduct=productRepository.save(registeredProduct);

        return modelMapper.map(savedProduct,ProductDTO.class);
    }

    @Override
    public ProductDTO deleteProduct(Long productId) {

        Product product=productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));

        productRepository.deleteById(productId);
        return modelMapper.map(product,ProductDTO.class);
    }

    @Override
    public ProductDTO uploadImageOfProduct(Long productId, MultipartFile file) throws IOException {

        Product product=productRepository.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product","productId",productId));

        String fileName=fileService.uploadImageToServer(path,file);

        product.setImage(fileName);
        Product savedProduct=productRepository.save(product);
        return modelMapper.map(savedProduct,ProductDTO.class);
    }

}
