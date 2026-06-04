package ru.kirillvodu.storage.application.servicies;

import org.springframework.stereotype.Service;
import ru.kirillvodu.storage.application.abstactions.repositories.AssemblyOrderRepository;
import ru.kirillvodu.storage.application.contracts.DTO.create.AssemblyOrderCreateDTO;
import ru.kirillvodu.storage.application.contracts.DTO.read.AssemblyOrderReadDTO;
import ru.kirillvodu.storage.application.contracts.DTO.update.AssemblyOrderUpdateDTO;
import ru.kirillvodu.storage.application.exceptions.ObjectNotFoundException;
import ru.kirillvodu.storage.application.mappers.AssemblyOrderMapper;
import ru.kirillvodu.storage.domain.orders.AssemblyOrder;
import ru.kirillvodu.storage.infrastructure.kafka.KafkaEventPublisher;
import ru.kirillvodu.storage.infrastructure.kafka.events.OrderApprovedEvent;

import java.util.List;
import java.util.UUID;

@Service
public class AssemblyOrderService {

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final AssemblyOrderMapper assemblyOrderMapper;
    private final KafkaEventPublisher publisher;

    public AssemblyOrderService(AssemblyOrderRepository assemblyOrderRepository,
                                AssemblyOrderMapper assemblyOrderMapper,
                                KafkaEventPublisher publisher) {
        this.assemblyOrderRepository = assemblyOrderRepository;
        this.assemblyOrderMapper = assemblyOrderMapper;
        this.publisher = publisher;
    }

    public List<AssemblyOrderReadDTO> getAll() {
        return assemblyOrderRepository.getAll().stream()
                .map(assemblyOrderMapper::toDto)
                .toList();
    }

    public AssemblyOrderReadDTO getById(UUID id) {
        return assemblyOrderRepository.getById(id)
                .map(assemblyOrderMapper::toDto)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("AssemblyOrder", id));
    }

    public AssemblyOrderReadDTO create(AssemblyOrderCreateDTO request) {
        AssemblyOrder order = AssemblyOrder.create(request.orderId(), request.orderType());
        return assemblyOrderMapper.toDto(assemblyOrderRepository.save(order));
    }

    public AssemblyOrderReadDTO save(AssemblyOrderUpdateDTO request) {
        AssemblyOrder order = AssemblyOrder.reconstruct(
                request.id(),
                request.orderId(),
                request.orderType(),
                request.status()
        );
        return assemblyOrderMapper.toDto(assemblyOrderRepository.save(order));
    }

    public void deleteById(UUID id) {
        assemblyOrderRepository.deleteById(id);
    }

    public void deleteAll() {
        assemblyOrderRepository.deleteAll();
    }

    public AssemblyOrderReadDTO assemble(UUID id) {
        AssemblyOrder order = assemblyOrderRepository.getById(id)
                .orElseThrow(() -> ObjectNotFoundException.idNotExist("AssemblyOrder", id));
        order.assemble();
        AssemblyOrder saved = assemblyOrderRepository.save(order);
        publisher.publish("order-approved",
                new OrderApprovedEvent(saved.getOrderId(), saved.getOrderType()));
        return assemblyOrderMapper.toDto(saved);
    }
}
