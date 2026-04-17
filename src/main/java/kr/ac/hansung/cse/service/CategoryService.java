package kr.ac.hansung.cse.service;

import kr.ac.hansung.cse.exception.DuplicateCategoryException;
import kr.ac.hansung.cse.model.Category;
import kr.ac.hansung.cse.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // 전체 카테고리 목록 조회
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // 카테고리 등록
    // readOnly = true를 메서드 단위에서 오버라이드하여 쓰기 가능하게 설정
    @Transactional
    public Category createCategory(String name) {
        // 동일한 이름의 카테고리가 이미 존재하면 예외 발생
        categoryRepository.findByName(name)
                .ifPresent(category -> {
                    throw new DuplicateCategoryException(name);
                });

        return categoryRepository.save(new Category(name));
    }

    // 카테고리 삭제
    @Transactional
    public void deleteCategory(Long id) {
        // 삭제 전 해당 카테고리에 연결된 상품 수 확인
        long count = categoryRepository.countProductsByCategoryId(id);

        // 연결된 상품이 있으면 삭제 불가
        if (count > 0) {
            throw new IllegalStateException("상품 " + count + "개가 연결되어 있어 삭제할 수 없습니다.");
        }

        categoryRepository.delete(id);
    }
}