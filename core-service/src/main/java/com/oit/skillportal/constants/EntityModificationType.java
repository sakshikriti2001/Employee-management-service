package com.oit.skillportal.constants;

import org.hibernate.sql.Delete;
import org.hibernate.sql.Update;

public enum EntityModificationType {
    Test,
    Create,
    Update,
    Delete,
    RequestAllocationRejection,
    RequestAllocationApproval,
    RequestAllocationEdit,
    AllocationRequestEdit,
    CreateEmployee,
    CreateAllocationHistory,
    CreateEmployeeCompetency,
    CreateEmployeeCompetencyAttribute,
    CreateResourceAllocation,
    CreateUser,
    CreateUserRole,
    EditEmployee,
    DeleteEmployee,
    ActiveEmployee,
    InActiveEmployee,

    DeleteEmployeeCompetencyAttribute,
    DeleteEmployeeCompetency,

    EditAllocationHistory,

    CreateCompetency,
    EditCompetency,

    DeleteCompetency,
    UpdatePerformanceRating
}

