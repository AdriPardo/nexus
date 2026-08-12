import Foundation

protocol LocalStore {
    func set(_ value: Data, forKey key: String) throws
    func data(forKey key: String) throws -> Data?
}
