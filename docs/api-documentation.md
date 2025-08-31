# NEXUS Backend API Documentation

## 📋 Overview

This document provides comprehensive API documentation for all NEXUS backend microservices. Each service exposes GraphQL APIs with consistent patterns for queries, mutations, and subscriptions.

## 🌍 GraphQL API Architecture

### Service Endpoints

| Service | Endpoint | Port | Description |
|---------|----------|------|-------------|
| API Gateway | `/graphql` | 8080 | Unified GraphQL endpoint |
| Employee Service | `/graphql` | 8081 | Employee management operations |
| Attendance Service | `/graphql` | 8082 | Attendance tracking operations |
| Leave Service | `/graphql` | 8083 | Leave management operations |
| Payroll Service | `/graphql` | 8084 | Payroll processing operations |
| Admin Service | `/graphql` | 8085 | User and system administration |
| Notification Service | `/graphql` | 8086 | Notification and communication |
| Reporting Service | `/graphql` | 8087 | Reports and analytics |

### Common Patterns

**Pagination Input**:
```graphql
input PaginationInput {
    page: Int = 0
    size: Int = 10
    sort: String = "createdAt"
    direction: SortDirection = DESC
}

enum SortDirection {
    ASC
    DESC
}
```

**Connection Pattern**:
```graphql
type Connection {
    edges: [Edge!]!
    pageInfo: PageInfo!
    totalCount: Int!
}

type Edge {
    node: Entity!
    cursor: String!
}

type PageInfo {
    hasNextPage: Boolean!
    hasPreviousPage: Boolean!
    startCursor: String
    endCursor: String
}
```

**Error Handling**:
```graphql
type Error {
    code: String!
    message: String!
    field: String
    details: String
}

union Result = Success | Error
```

## 👥 Employee Service API

### Schema Definition

```graphql
# Employee Types
type Employee {
    id: ID!
    employeeCode: String!
    firstName: String!
    lastName: String!
    fullName: String!
    email: String!
    phoneNumber: String
    status: EmployeeStatus!
    hireDate: DateTime
    terminationDate: DateTime
    department: Department
    position: Position
    manager: Employee
    directReports: [Employee!]!
    profilePicture: String
    emergencyContacts: [EmergencyContact!]!
    addresses: [Address!]!
    createdAt: DateTime!
    updatedAt: DateTime!
}

enum EmployeeStatus {
    ACTIVE
    INACTIVE
    TERMINATED
    DELETED
}

type Department {
    id: ID!
    name: String!
    code: String!
    description: String
    manager: Employee
    parentDepartment: Department
    childDepartments: [Department!]!
    employees: [Employee!]!
    employeeCount: Int!
    isActive: Boolean!
}

type Position {
    id: ID!
    title: String!
    code: String!
    description: String
    department: Department!
    level: PositionLevel
    employees: [Employee!]!
    isActive: Boolean!
}

type PositionLevel {
    id: ID!
    name: String!
    rank: Int!
    description: String
}

type EmergencyContact {
    id: ID!
    name: String!
    relationship: String!
    phoneNumber: String!
    email: String
    isPrimary: Boolean!
}

type Address {
    id: ID!
    type: AddressType!
    street: String!
    city: String!
    state: String!
    zipCode: String!
    country: String!
    isPrimary: Boolean!
}

enum AddressType {
    HOME
    WORK
    MAILING
}

# Input Types
input CreateEmployeeInput {
    employeeCode: String!
    firstName: String!
    lastName: String!
    email: String!
    phoneNumber: String
    hireDate: DateTime
    departmentId: ID!
    positionId: ID!
    managerId: ID
    emergencyContacts: [EmergencyContactInput!]
    addresses: [AddressInput!]
}

input UpdateEmployeeInput {
    firstName: String
    lastName: String
    email: String
    phoneNumber: String
    departmentId: ID
    positionId: ID
    managerId: ID
    profilePicture: String
}

input EmergencyContactInput {
    name: String!
    relationship: String!
    phoneNumber: String!
    email: String
    isPrimary: Boolean = false
}

input AddressInput {
    type: AddressType!
    street: String!
    city: String!
    state: String!
    zipCode: String!
    country: String!
    isPrimary: Boolean = false
}

input EmployeeFilter {
    status: EmployeeStatus
    departmentId: ID
    positionId: ID
    managerId: ID
    searchTerm: String
    hiredAfter: DateTime
    hiredBefore: DateTime
    isActive: Boolean
}

# Connection Types
type EmployeeConnection {
    edges: [EmployeeEdge!]!
    pageInfo: PageInfo!
    totalCount: Int!
}

type EmployeeEdge {
    node: Employee!
    cursor: String!
}
```

### Queries

```graphql
type Query {
    # Employee Queries
    employees(filter: EmployeeFilter, pagination: PaginationInput): EmployeeConnection!
    employee(id: ID!): Employee
    employeeByCode(code: String!): Employee
    employeeByEmail(email: String!): Employee
    employeeStats: EmployeeStats!
    
    # Department Queries
    departments: [Department!]!
    department(id: ID!): Department
    departmentHierarchy: [Department!]!
    
    # Position Queries
    positions(departmentId: ID): [Position!]!
    position(id: ID!): Position
    positionLevels: [PositionLevel!]!
}

type EmployeeStats {
    totalEmployees: Int!
    activeEmployees: Int!
    inactiveEmployees: Int!
    terminatedEmployees: Int!
    newHiresThisMonth: Int!
    newHiresThisYear: Int!
    departmentDistribution: [DepartmentStats!]!
}

type DepartmentStats {
    department: Department!
    employeeCount: Int!
    activeCount: Int!
    inactiveCount: Int!
}
```

### Mutations

```graphql
type Mutation {
    # Employee Mutations
    createEmployee(input: CreateEmployeeInput!): Employee!
    updateEmployee(id: ID!, input: UpdateEmployeeInput!): Employee!
    deleteEmployee(id: ID!): Boolean!
    
    # Employee Status Mutations
    activateEmployee(id: ID!): Employee!
    deactivateEmployee(id: ID!): Employee!
    terminateEmployee(id: ID!, terminationDate: DateTime): Employee!
    
    # Employee Profile Mutations
    uploadProfilePicture(employeeId: ID!, file: Upload!): Employee!
    addEmergencyContact(employeeId: ID!, input: EmergencyContactInput!): Employee!
    updateEmergencyContact(employeeId: ID!, contactId: ID!, input: EmergencyContactInput!): Employee!
    removeEmergencyContact(employeeId: ID!, contactId: ID!): Boolean!
    
    # Address Mutations
    addAddress(employeeId: ID!, input: AddressInput!): Employee!
    updateAddress(employeeId: ID!, addressId: ID!, input: AddressInput!): Employee!
    removeAddress(employeeId: ID!, addressId: ID!): Boolean!
    
    # Department Mutations
    createDepartment(input: CreateDepartmentInput!): Department!
    updateDepartment(id: ID!, input: UpdateDepartmentInput!): Department!
    deleteDepartment(id: ID!): Boolean!
    
    # Position Mutations
    createPosition(input: CreatePositionInput!): Position!
    updatePosition(id: ID!, input: UpdatePositionInput!): Position!
    deletePosition(id: ID!): Boolean!
}
```

### Subscriptions

```graphql
type Subscription {
    employeeCreated: Employee!
    employeeUpdated: Employee!
    employeeDeleted: ID!
    employeeStatusChanged: Employee!
}
```

### Example Queries

**Fetch All Employees with Pagination**:
```graphql
query GetEmployees($filter: EmployeeFilter, $pagination: PaginationInput) {
    employees(filter: $filter, pagination: $pagination) {
        edges {
            node {
                id
                employeeCode
                firstName
                lastName
                fullName
                email
                status
                hireDate
                department {
                    id
                    name
                    code
                }
                position {
                    id
                    title
                    level {
                        name
                        rank
                    }
                }
                manager {
                    id
                    fullName
                    employeeCode
                }
            }
            cursor
        }
        pageInfo {
            hasNextPage
            hasPreviousPage
            startCursor
            endCursor
        }
        totalCount
    }
}
```

**Create New Employee**:
```graphql
mutation CreateEmployee($input: CreateEmployeeInput!) {
    createEmployee(input: $input) {
        id
        employeeCode
        firstName
        lastName
        fullName
        email
        status
        hireDate
        department {
            name
        }
        position {
            title
        }
        createdAt
    }
}
```

**Variables**:
```json
{
    "input": {
        "employeeCode": "EMP001",
        "firstName": "John",
        "lastName": "Doe",
        "email": "john.doe@company.com",
        "phoneNumber": "+1-555-0123",
        "hireDate": "2024-01-15",
        "departmentId": "dept-123",
        "positionId": "pos-456",
        "emergencyContacts": [
            {
                "name": "Jane Doe",
                "relationship": "Spouse",
                "phoneNumber": "+1-555-0124",
                "email": "jane.doe@email.com",
                "isPrimary": true
            }
        ],
        "addresses": [
            {
                "type": "HOME",
                "street": "123 Main St",
                "city": "Anytown",
                "state": "CA",
                "zipCode": "12345",
                "country": "USA",
                "isPrimary": true
            }
        ]
    }
}
```

## ⏰ Attendance Service API

### Schema Definition

```graphql
type Attendance {
    id: ID!
    employee: Employee!
    date: Date!
    clockIn: DateTime
    clockOut: DateTime
    break1Start: DateTime
    break1End: DateTime
    break2Start: DateTime
    break2End: DateTime
    lunchStart: DateTime
    lunchEnd: DateTime
    totalHours: Float
    regularHours: Float
    overtimeHours: Float
    status: AttendanceStatus!
    shift: Shift
    location: Location
    device: BiometricDevice
    notes: String
    approvedBy: Employee
    approvedAt: DateTime
    createdAt: DateTime!
    updatedAt: DateTime!
}

enum AttendanceStatus {
    PRESENT
    ABSENT
    LATE
    HALF_DAY
    HOLIDAY
    WEEKEND
    LEAVE
    PENDING_APPROVAL
}

type Shift {
    id: ID!
    name: String!
    code: String!
    startTime: Time!
    endTime: Time!
    breakDuration: Int! # in minutes
    lunchDuration: Int! # in minutes
    isFlexible: Boolean!
    graceTimeBefore: Int! # in minutes
    graceTimeAfter: Int! # in minutes
    isActive: Boolean!
}

type Location {
    id: ID!
    name: String!
    address: String!
    latitude: Float
    longitude: Float
    radius: Int # geo-fence radius in meters
    isActive: Boolean!
}

type BiometricDevice {
    id: ID!
    name: String!
    deviceId: String!
    location: Location!
    type: DeviceType!
    isOnline: Boolean!
    lastSyncAt: DateTime
}

enum DeviceType {
    FINGERPRINT
    FACE_RECOGNITION
    CARD_READER
    MOBILE_APP
}

type AttendanceStats {
    totalDays: Int!
    presentDays: Int!
    absentDays: Int!
    lateDays: Int!
    overtimeDays: Int!
    averageHours: Float!
    totalHours: Float!
    totalRegularHours: Float!
    totalOvertimeHours: Float!
}

# Input Types
input AttendanceFilter {
    employeeId: ID
    departmentId: ID
    dateFrom: Date
    dateTo: Date
    status: AttendanceStatus
    shiftId: ID
    locationId: ID
}

input ClockInInput {
    employeeId: ID!
    timestamp: DateTime!
    locationId: ID
    deviceId: ID
    notes: String
}

input ClockOutInput {
    attendanceId: ID!
    timestamp: DateTime!
    locationId: ID
    deviceId: ID
    notes: String
}

input CreateShiftInput {
    name: String!
    code: String!
    startTime: Time!
    endTime: Time!
    breakDuration: Int!
    lunchDuration: Int!
    isFlexible: Boolean = false
    graceTimeBefore: Int = 15
    graceTimeAfter: Int = 15
}
```

### Queries

```graphql
type Query {
    # Attendance Queries
    attendances(filter: AttendanceFilter, pagination: PaginationInput): AttendanceConnection!
    attendance(id: ID!): Attendance
    employeeAttendance(employeeId: ID!, dateFrom: Date!, dateTo: Date!): [Attendance!]!
    attendanceStats(employeeId: ID, dateFrom: Date!, dateTo: Date!): AttendanceStats!
    
    # Shift Queries
    shifts: [Shift!]!
    shift(id: ID!): Shift
    employeeShift(employeeId: ID!): Shift
    
    # Location Queries
    locations: [Location!]!
    location(id: ID!): Location
    
    # Device Queries
    biometricDevices: [BiometricDevice!]!
    biometricDevice(id: ID!): BiometricDevice
    onlineDevices: [BiometricDevice!]!
}
```

### Mutations

```graphql
type Mutation {
    # Clock Operations
    clockIn(input: ClockInInput!): Attendance!
    clockOut(input: ClockOutInput!): Attendance!
    startBreak(attendanceId: ID!, timestamp: DateTime!): Attendance!
    endBreak(attendanceId: ID!, timestamp: DateTime!): Attendance!
    startLunch(attendanceId: ID!, timestamp: DateTime!): Attendance!
    endLunch(attendanceId: ID!, timestamp: DateTime!): Attendance!
    
    # Manual Attendance
    createManualAttendance(input: CreateAttendanceInput!): Attendance!
    updateAttendance(id: ID!, input: UpdateAttendanceInput!): Attendance!
    deleteAttendance(id: ID!): Boolean!
    
    # Approval
    approveAttendance(id: ID!, notes: String): Attendance!
    rejectAttendance(id: ID!, reason: String!): Attendance!
    bulkApproveAttendances(ids: [ID!]!, notes: String): [Attendance!]!
    
    # Shift Management
    createShift(input: CreateShiftInput!): Shift!
    updateShift(id: ID!, input: UpdateShiftInput!): Shift!
    deleteShift(id: ID!): Boolean!
    assignShiftToEmployee(employeeId: ID!, shiftId: ID!): Boolean!
    
    # Location Management
    createLocation(input: CreateLocationInput!): Location!
    updateLocation(id: ID!, input: UpdateLocationInput!): Location!
    deleteLocation(id: ID!): Boolean!
}
```

### Subscriptions

```graphql
type Subscription {
    attendanceUpdated: Attendance!
    employeeClockedIn: Attendance!
    employeeClockedOut: Attendance!
    deviceStatusChanged: BiometricDevice!
}
```

## 🏖️ Leave Service API

### Schema Definition

```graphql
type LeaveApplication {
    id: ID!
    employee: Employee!
    leaveType: LeaveType!
    startDate: Date!
    endDate: Date!
    totalDays: Float!
    reason: String!
    status: LeaveStatus!
    appliedAt: DateTime!
    approvalHistory: [ApprovalHistory!]!
    documents: [Document!]!
    emergencyContact: String
    coveringEmployee: Employee
    handoverNotes: String
    createdAt: DateTime!
    updatedAt: DateTime!
}

enum LeaveStatus {
    PENDING
    APPROVED
    REJECTED
    CANCELLED
    PARTIALLY_APPROVED
}

type LeaveType {
    id: ID!
    name: String!
    code: String!
    description: String
    maxDaysPerYear: Int
    maxConsecutiveDays: Int
    isCarryForward: Boolean!
    isPaidLeave: Boolean!
    requiresApproval: Boolean!
    requiresDocuments: Boolean!
    isActive: Boolean!
    applicableFor: [EmployeeCategory!]!
}

enum EmployeeCategory {
    ALL
    PERMANENT
    CONTRACT
    PROBATION
    INTERN
}

type LeaveBalance {
    id: ID!
    employee: Employee!
    leaveType: LeaveType!
    year: Int!
    allocatedDays: Float!
    usedDays: Float!
    pendingDays: Float!
    availableDays: Float!
    carriedForwardDays: Float!
    lapsedDays: Float!
}

type ApprovalHistory {
    id: ID!
    approver: Employee!
    status: LeaveStatus!
    comments: String
    approvedAt: DateTime!
    level: Int!
}

type Document {
    id: ID!
    name: String!
    url: String!
    type: String!
    size: Int!
    uploadedAt: DateTime!
}

# Input Types
input CreateLeaveApplicationInput {
    leaveTypeId: ID!
    startDate: Date!
    endDate: Date!
    reason: String!
    emergencyContact: String
    coveringEmployeeId: ID
    handoverNotes: String
    documents: [Upload!]
}

input LeaveApplicationFilter {
    employeeId: ID
    departmentId: ID
    leaveTypeId: ID
    status: LeaveStatus
    startDate: Date
    endDate: Date
    appliedAfter: DateTime
    appliedBefore: DateTime
}
```

### Queries

```graphql
type Query {
    # Leave Application Queries
    leaveApplications(filter: LeaveApplicationFilter, pagination: PaginationInput): LeaveApplicationConnection!
    leaveApplication(id: ID!): LeaveApplication
    myLeaveApplications: [LeaveApplication!]!
    pendingLeaveApplications: [LeaveApplication!]!
    
    # Leave Balance Queries
    leaveBalances(employeeId: ID, year: Int): [LeaveBalance!]!
    myLeaveBalances(year: Int): [LeaveBalance!]!
    leaveBalance(employeeId: ID!, leaveTypeId: ID!, year: Int!): LeaveBalance
    
    # Leave Type Queries
    leaveTypes: [LeaveType!]!
    leaveType(id: ID!): LeaveType
    applicableLeaveTypes(employeeId: ID!): [LeaveType!]!
    
    # Reports
    leaveReport(filter: LeaveReportFilter!): LeaveReport!
    teamLeaveCalendar(departmentId: ID!, startDate: Date!, endDate: Date!): [LeaveCalendarEntry!]!
}

type LeaveReport {
    totalApplications: Int!
    approvedApplications: Int!
    rejectedApplications: Int!
    pendingApplications: Int!
    leaveTypeBreakdown: [LeaveTypeStats!]!
    departmentBreakdown: [DepartmentLeaveStats!]!
}

type LeaveCalendarEntry {
    date: Date!
    employee: Employee!
    leaveType: LeaveType!
    status: LeaveStatus!
}
```

### Mutations

```graphql
type Mutation {
    # Leave Application Mutations
    applyForLeave(input: CreateLeaveApplicationInput!): LeaveApplication!
    updateLeaveApplication(id: ID!, input: UpdateLeaveApplicationInput!): LeaveApplication!
    cancelLeaveApplication(id: ID!, reason: String): LeaveApplication!
    
    # Approval Mutations
    approveLeaveApplication(id: ID!, comments: String): LeaveApplication!
    rejectLeaveApplication(id: ID!, reason: String!): LeaveApplication!
    partiallyApproveLeave(id: ID!, approvedStartDate: Date!, approvedEndDate: Date!, comments: String): LeaveApplication!
    
    # Bulk Operations
    bulkApproveLeaves(ids: [ID!]!, comments: String): [LeaveApplication!]!
    bulkRejectLeaves(ids: [ID!]!, reason: String!): [LeaveApplication!]!
    
    # Leave Type Management
    createLeaveType(input: CreateLeaveTypeInput!): LeaveType!
    updateLeaveType(id: ID!, input: UpdateLeaveTypeInput!): LeaveType!
    deleteLeaveType(id: ID!): Boolean!
    
    # Leave Balance Management
    allocateLeaveBalance(input: AllocateLeaveBalanceInput!): LeaveBalance!
    adjustLeaveBalance(id: ID!, adjustment: Float!, reason: String!): LeaveBalance!
    carryForwardLeaves(year: Int!): [LeaveBalance!]!
}
```

## 💰 Payroll Service API

### Schema Definition

```graphql
type Payroll {
    id: ID!
    employee: Employee!
    payPeriod: PayPeriod!
    salaryTemplate: SalaryTemplate!
    basicSalary: Float!
    allowances: [PayrollComponent!]!
    deductions: [PayrollComponent!]!
    overtime: OvertimeCalculation
    grossSalary: Float!
    netSalary: Float!
    totalDeductions: Float!
    totalAllowances: Float!
    taxDeductions: [TaxComponent!]!
    status: PayrollStatus!
    processedAt: DateTime
    approvedBy: Employee
    approvedAt: DateTime
    payslip: Payslip
    createdAt: DateTime!
    updatedAt: DateTime!
}

enum PayrollStatus {
    DRAFT
    CALCULATED
    APPROVED
    PAID
    CANCELLED
}

type PayPeriod {
    id: ID!
    name: String!
    startDate: Date!
    endDate: Date!
    payDate: Date!
    status: PayPeriodStatus!
    totalEmployees: Int!
    totalAmount: Float!
}

enum PayPeriodStatus {
    OPEN
    CALCULATING
    CALCULATED
    APPROVED
    PAID
    CLOSED
}

type SalaryTemplate {
    id: ID!
    name: String!
    description: String
    basicSalaryPercentage: Float!
    components: [SalaryComponent!]!
    isActive: Boolean!
    applicableFor: [EmployeeCategory!]!
}

type SalaryComponent {
    id: ID!
    name: String!
    code: String!
    type: ComponentType!
    calculationType: CalculationType!
    amount: Float
    percentage: Float
    isFixed: Boolean!
    isTaxable: Boolean!
    isStatutory: Boolean!
    formula: String
    conditions: String
}

enum ComponentType {
    ALLOWANCE
    DEDUCTION
    REIMBURSEMENT
    STATUTORY
}

enum CalculationType {
    FIXED_AMOUNT
    PERCENTAGE_OF_BASIC
    PERCENTAGE_OF_GROSS
    FORMULA_BASED
    ATTENDANCE_BASED
}

type PayrollComponent {
    component: SalaryComponent!
    calculatedAmount: Float!
    actualAmount: Float!
    adjustmentAmount: Float!
    adjustmentReason: String
}

type OvertimeCalculation {
    regularHours: Float!
    overtimeHours: Float!
    holidayHours: Float!
    regularRate: Float!
    overtimeRate: Float!
    holidayRate: Float!
    totalOvertimeAmount: Float!
}

type TaxComponent {
    name: String!
    type: String!
    rate: Float!
    amount: Float!
    exemption: Float!
}

type Payslip {
    id: ID!
    payroll: Payroll!
    payslipNumber: String!
    generatedAt: DateTime!
    pdfUrl: String!
    emailSent: Boolean!
    emailSentAt: DateTime
}

# Input Types
input PayrollFilter {
    employeeId: ID
    departmentId: ID
    payPeriodId: ID
    status: PayrollStatus
    processedAfter: DateTime
    processedBefore: DateTime
}

input ProcessPayrollInput {
    payPeriodId: ID!
    employeeIds: [ID!]
    recalculate: Boolean = false
}

input PayrollAdjustmentInput {
    payrollId: ID!
    componentId: ID!
    adjustmentAmount: Float!
    reason: String!
}
```

### Queries

```graphql
type Query {
    # Payroll Queries
    payrolls(filter: PayrollFilter, pagination: PaginationInput): PayrollConnection!
    payroll(id: ID!): Payroll
    employeePayrolls(employeeId: ID!, year: Int): [Payroll!]!
    myPayrolls(year: Int): [Payroll!]!
    
    # Pay Period Queries
    payPeriods(year: Int): [PayPeriod!]!
    payPeriod(id: ID!): PayPeriod
    currentPayPeriod: PayPeriod
    
    # Salary Template Queries
    salaryTemplates: [SalaryTemplate!]!
    salaryTemplate(id: ID!): SalaryTemplate
    employeeSalaryTemplate(employeeId: ID!): SalaryTemplate
    
    # Component Queries
    salaryComponents: [SalaryComponent!]!
    salaryComponent(id: ID!): SalaryComponent
    
    # Reports
    payrollSummary(payPeriodId: ID!): PayrollSummary!
    costCenterReport(payPeriodId: ID!): [CostCenterStats!]!
    taxReport(payPeriodId: ID!): TaxReport!
}

type PayrollSummary {
    payPeriod: PayPeriod!
    totalEmployees: Int!
    totalGrossSalary: Float!
    totalNetSalary: Float!
    totalDeductions: Float!
    totalTax: Float!
    departmentBreakdown: [DepartmentPayrollStats!]!
}
```

### Mutations

```graphql
type Mutation {
    # Payroll Processing
    processPayroll(input: ProcessPayrollInput!): [Payroll!]!
    recalculatePayroll(payrollId: ID!): Payroll!
    approvePayroll(payrollId: ID!, comments: String): Payroll!
    bulkApprovePayrolls(payrollIds: [ID!]!, comments: String): [Payroll!]!
    
    # Adjustments
    addPayrollAdjustment(input: PayrollAdjustmentInput!): Payroll!
    removePayrollAdjustment(payrollId: ID!, componentId: ID!): Payroll!
    
    # Pay Period Management
    createPayPeriod(input: CreatePayPeriodInput!): PayPeriod!
    closePayPeriod(payPeriodId: ID!): PayPeriod!
    reopenPayPeriod(payPeriodId: ID!): PayPeriod!
    
    # Template Management
    createSalaryTemplate(input: CreateSalaryTemplateInput!): SalaryTemplate!
    updateSalaryTemplate(id: ID!, input: UpdateSalaryTemplateInput!): SalaryTemplate!
    deleteSalaryTemplate(id: ID!): Boolean!
    
    # Component Management
    createSalaryComponent(input: CreateSalaryComponentInput!): SalaryComponent!
    updateSalaryComponent(id: ID!, input: UpdateSalaryComponentInput!): SalaryComponent!
    deleteSalaryComponent(id: ID!): Boolean!
    
    # Payslip Operations
    generatePayslips(payPeriodId: ID!, employeeIds: [ID!]): [Payslip!]!
    regeneratePayslip(payrollId: ID!): Payslip!
    emailPayslips(payslipIds: [ID!]!): Boolean!
}
```

## 🔐 Admin Service API

### Schema Definition

```graphql
type User {
    id: ID!
    username: String!
    email: String!
    firstName: String!
    lastName: String!
    fullName: String!
    isActive: Boolean!
    roles: [Role!]!
    permissions: [Permission!]!
    lastLoginAt: DateTime
    createdAt: DateTime!
    updatedAt: DateTime!
}

type Role {
    id: ID!
    name: String!
    code: String!
    description: String
    permissions: [Permission!]!
    isSystem: Boolean!
    isActive: Boolean!
    userCount: Int!
}

type Permission {
    id: ID!
    name: String!
    code: String!
    resource: String!
    action: String!
    description: String
    isSystem: Boolean!
}

type SystemConfiguration {
    id: ID!
    category: String!
    key: String!
    value: String!
    dataType: ConfigDataType!
    description: String
    isEditable: Boolean!
    isVisible: Boolean!
    updatedBy: User
    updatedAt: DateTime!
}

enum ConfigDataType {
    STRING
    INTEGER
    FLOAT
    BOOLEAN
    JSON
    ENCRYPTED
}

type AuditLog {
    id: ID!
    user: User
    action: String!
    resource: String!
    resourceId: String
    oldValues: String
    newValues: String
    ipAddress: String
    userAgent: String
    timestamp: DateTime!
}

# Input Types
input CreateUserInput {
    username: String!
    email: String!
    firstName: String!
    lastName: String!
    password: String!
    roleIds: [ID!]!
    isActive: Boolean = true
}

input UpdateUserInput {
    email: String
    firstName: String
    lastName: String
    roleIds: [ID!]
    isActive: Boolean
}

input UserFilter {
    isActive: Boolean
    roleId: ID
    searchTerm: String
}

input CreateRoleInput {
    name: String!
    code: String!
    description: String
    permissionIds: [ID!]!
}

input AuditLogFilter {
    userId: ID
    action: String
    resource: String
    dateFrom: DateTime
    dateTo: DateTime
}
```

### Queries

```graphql
type Query {
    # User Management
    users(filter: UserFilter, pagination: PaginationInput): UserConnection!
    user(id: ID!): User
    currentUser: User!
    
    # Role Management
    roles: [Role!]!
    role(id: ID!): Role
    
    # Permission Management
    permissions: [Permission!]!
    permission(id: ID!): Permission
    resourcePermissions(resource: String!): [Permission!]!
    
    # System Configuration
    systemConfigurations(category: String): [SystemConfiguration!]!
    systemConfiguration(key: String!): SystemConfiguration
    
    # Audit Logs
    auditLogs(filter: AuditLogFilter, pagination: PaginationInput): AuditLogConnection!
    
    # System Health
    systemHealth: SystemHealth!
    systemStats: SystemStats!
}

type SystemHealth {
    status: HealthStatus!
    services: [ServiceHealth!]!
    database: DatabaseHealth!
    cache: CacheHealth!
}

enum HealthStatus {
    HEALTHY
    DEGRADED
    UNHEALTHY
}

type SystemStats {
    totalUsers: Int!
    activeUsers: Int!
    totalEmployees: Int!
    systemUptime: String!
    memoryUsage: Float!
    cpuUsage: Float!
}
```

### Mutations

```graphql
type Mutation {
    # User Management
    createUser(input: CreateUserInput!): User!
    updateUser(id: ID!, input: UpdateUserInput!): User!
    deleteUser(id: ID!): Boolean!
    activateUser(id: ID!): User!
    deactivateUser(id: ID!): User!
    resetUserPassword(id: ID!): String!
    changePassword(oldPassword: String!, newPassword: String!): Boolean!
    
    # Role Management
    createRole(input: CreateRoleInput!): Role!
    updateRole(id: ID!, input: UpdateRoleInput!): Role!
    deleteRole(id: ID!): Boolean!
    assignRoleToUser(userId: ID!, roleId: ID!): User!
    removeRoleFromUser(userId: ID!, roleId: ID!): User!
    
    # Permission Management
    createPermission(input: CreatePermissionInput!): Permission!
    updatePermission(id: ID!, input: UpdatePermissionInput!): Permission!
    deletePermission(id: ID!): Boolean!
    
    # System Configuration
    updateSystemConfiguration(key: String!, value: String!): SystemConfiguration!
    createSystemConfiguration(input: CreateSystemConfigurationInput!): SystemConfiguration!
    deleteSystemConfiguration(key: String!): Boolean!
    
    # System Operations
    clearCache: Boolean!
    reloadConfiguration: Boolean!
    backupSystem: String!
}
```

## 📊 Common Error Handling

### Error Types

```graphql
interface Error {
    code: String!
    message: String!
    timestamp: DateTime!
}

type ValidationError implements Error {
    code: String!
    message: String!
    timestamp: DateTime!
    field: String!
    rejectedValue: String
}

type BusinessLogicError implements Error {
    code: String!
    message: String!
    timestamp: DateTime!
    details: String
}

type AuthenticationError implements Error {
    code: String!
    message: String!
    timestamp: DateTime!
}

type AuthorizationError implements Error {
    code: String!
    message: String!
    timestamp: DateTime!
    requiredPermission: String
}

type SystemError implements Error {
    code: String!
    message: String!
    timestamp: DateTime!
    traceId: String
}
```

### Common Error Codes

| Code | Description | HTTP Status |
|------|-------------|-------------|
| `VALIDATION_ERROR` | Input validation failed | 400 |
| `UNAUTHORIZED` | Authentication required | 401 |
| `FORBIDDEN` | Insufficient permissions | 403 |
| `RESOURCE_NOT_FOUND` | Requested resource not found | 404 |
| `DUPLICATE_RESOURCE` | Resource already exists | 409 |
| `BUSINESS_RULE_VIOLATION` | Business logic constraint violated | 422 |
| `EXTERNAL_SERVICE_ERROR` | External service unavailable | 503 |
| `INTERNAL_SERVER_ERROR` | Unexpected system error | 500 |

## 🔒 Authentication & Authorization

### JWT Token Structure

```json
{
    "sub": "user123",
    "iss": "nexus-auth-service",
    "aud": "nexus-api",
    "exp": 1640995200,
    "iat": 1640991600,
    "roles": ["HR_MANAGER", "EMPLOYEE"],
    "permissions": [
        "EMPLOYEE_READ",
        "EMPLOYEE_CREATE",
        "EMPLOYEE_UPDATE",
        "LEAVE_APPROVE"
    ],
    "employee_id": "emp-456",
    "department_id": "dept-789"
}
```

### Authorization Headers

```http
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Permission-based Access Control

```graphql
# Example: Only users with EMPLOYEE_CREATE permission can create employees
mutation CreateEmployee($input: CreateEmployeeInput!) @auth(permission: "EMPLOYEE_CREATE") {
    createEmployee(input: $input) {
        id
        employeeCode
        fullName
    }
}

# Example: Users can only view their own data or have EMPLOYEE_READ permission
query GetEmployee($id: ID!) @auth(permission: "EMPLOYEE_READ", owner: "employee_id") {
    employee(id: $id) {
        id
        fullName
        email
    }
}
```

## 📈 Rate Limiting

### Rate Limit Headers

```http
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 999
X-RateLimit-Reset: 1640995200
```

### Rate Limit Policies

| Endpoint Type | Limit | Window |
|---------------|-------|--------|
| Authentication | 10 requests | 1 minute |
| Query Operations | 1000 requests | 1 hour |
| Mutation Operations | 100 requests | 1 hour |
| File Upload | 10 requests | 1 hour |
| Reports | 50 requests | 1 hour |

## 🏷️ API Versioning

### Version Header

```http
API-Version: v1
```

### Deprecation Warnings

```http
Deprecation: true
Sunset: Sat, 31 Dec 2024 23:59:59 GMT
Link: <https://api.nexus.com/v2/docs>; rel="successor-version"
```

---

This comprehensive API documentation provides developers with all the information needed to integrate with the NEXUS backend services effectively. Each service follows consistent patterns for queries, mutations, error handling, and security implementation.