import kotlin.random.Random

open class Matrix {

    protected val data: Array<DoubleArray>

    val rows: Int
        get() = data.size

    val cols: Int
        get() = data[0].size

    // Конструктор 1: создание матрицы заданного размера

    constructor(
        rows: Int,
        cols: Int,
        randomFill: Boolean = false
    ) {
        require(rows > 0) {
            "Количество строк должно быть положительным"
        }

        require(cols > 0) {
            "Количество столбцов должно быть положительным"
        }

        data = Array(rows) {
            DoubleArray(cols) {
                if (randomFill) Random.nextDouble(1.0, 10.0)
                else 0.0
            }
        }
    }

    // Конструктор 2: создание матрицы из готового массива

    constructor(values: Array<DoubleArray>) {

        require(values.isNotEmpty()) {
            "Матрица не может быть пустой"
        }

        require(values[0].isNotEmpty()) {
            "Матрица должна содержать хотя бы один столбец"
        }

        val columnCount = values[0].size

        require(values.all { it.size == columnCount }) {
            "Все строки матрицы должны иметь одинаковую длину"
        }

        data = Array(values.size) { i ->
            values[i].copyOf()
        }
    }

    operator fun get(i: Int, j: Int): Double {
        require(i in 0 until rows && j in 0 until cols) {
            "Индекс выходит за границы матрицы"
        }

        return data[i][j]
    }

    operator fun set(i: Int, j: Int, value: Double) {
        require(i in 0 until rows && j in 0 until cols) {
            "Индекс выходит за границы матрицы"
        }

        data[i][j] = value
    }

    operator fun plus(other: Matrix): Matrix {

        require(rows == other.rows && cols == other.cols) {
            "Для сложения размеры матриц должны совпадать"
        }

        val result = Matrix(rows, cols)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result[i, j] = this[i, j] + other[i, j]
            }
        }

        return result
    }


    operator fun minus(other: Matrix): Matrix {

        require(rows == other.rows && cols == other.cols) {
            "Для вычитания размеры матриц должны совпадать"
        }

        val result = Matrix(rows, cols)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result[i, j] = this[i, j] - other[i, j]
            }
        }

        return result
    }


    operator fun times(other: Matrix): Matrix {

        require(cols == other.rows) {
            "Количество столбцов первой матрицы должно " +
                    "совпадать с количеством строк второй"
        }

        val result = Matrix(rows, other.cols)

        for (i in 0 until rows) {
            for (j in 0 until other.cols) {

                var sum = 0.0

                for (k in 0 until cols) {
                    sum += this[i, k] * other[k, j]
                }

                result[i, j] = sum
            }
        }

        return result
    }


    fun transpose(): Matrix {

        val result = Matrix(cols, rows)

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                result[j, i] = this[i, j]
            }
        }

        return result
    }


    fun printMatrix() {

        for (i in 0 until rows) {
            for (j in 0 until cols) {
                print("%.2f\t".format(this[i, j]))
            }
            println()
        }
    }
}


class SquareMatrix : Matrix {

    // Конструктор 1: квадратная матрица заданного размера

    constructor(
        size: Int,
        randomFill: Boolean = false
    ) : super(size, size, randomFill)

    // Конструктор 2: квадратная матрица из массива

    constructor(values: Array<DoubleArray>) : super(values) {

        require(rows == cols) {
            "Квадратная матрица должна иметь одинаковое " +
                    "количество строк и столбцов"
        }
    }

    fun determinant(): Double {

        val matrix = Array(rows) { i ->
            DoubleArray(cols) { j -> this[i, j] }
        }

        var det = 1.0
        var sign = 1.0

        for (i in 0 until rows) {
            var maxRow = i

            for (j in i + 1 until rows) {
                if (kotlin.math.abs(matrix[j][i]) >
                    kotlin.math.abs(matrix[maxRow][i])) {
                    maxRow = j
                }
            }

            if (kotlin.math.abs(matrix[maxRow][i]) < 1e-10) {
                return 0.0
            }

            if (maxRow != i) {
                val temp = matrix[i]
                matrix[i] = matrix[maxRow]
                matrix[maxRow] = temp

                sign *= -1
            }

            val pivot = matrix[i][i]

            det *= pivot


            for (j in i + 1 until rows) {

                val factor = matrix[j][i] / pivot

                for (k in i until cols) {
                    matrix[j][k] -= factor * matrix[i][k]
                }
            }
        }

        return det * sign
    }


    fun inverse(): SquareMatrix? {

        val n = rows


        val augmented = Array(n) { i ->
            DoubleArray(2 * n) { j ->

                if (j < n) {
                    this[i, j]
                } else {
                    if (j - n == i) 1.0 else 0.0
                }
            }
        }

        for (i in 0 until n) {


            var maxRow = i

            for (j in i + 1 until n) {
                if (kotlin.math.abs(augmented[j][i]) >
                    kotlin.math.abs(augmented[maxRow][i])) {
                    maxRow = j
                }
            }


            if (kotlin.math.abs(augmented[maxRow][i]) < 1e-10) {
                return null
            }


            val temp = augmented[i]
            augmented[i] = augmented[maxRow]
            augmented[maxRow] = temp



            val pivot = augmented[i][i]

            for (j in 0 until 2 * n) {
                augmented[i][j] /= pivot
            }


            for (k in 0 until n) {

                if (k == i) continue

                val factor = augmented[k][i]

                for (j in 0 until 2 * n) {
                    augmented[k][j] -=
                        factor * augmented[i][j]
                }
            }
        }



        val inverseData = Array(n) { i ->
            DoubleArray(n) { j ->
                augmented[i][j + n]
            }
        }

        return SquareMatrix(inverseData)
    }
}

fun readPositiveInt(message: String): Int {

    while (true) {

        print(message)

        val number = readLine()?.toIntOrNull()

        if (number != null && number > 0) {
            return number
        }

        println("Ошибка! Введите положительное целое число.")
    }
}


fun main() {

    try {

        println("СОЗДАНИЕ МАТРИЦ")

        val rows = readPositiveInt("Количество строк: ")
        val cols = readPositiveInt("Количество столбцов: ")


        val A = Matrix(rows, cols, true)

        println("\nМатрица A:")
        A.printMatrix()


        val B = Matrix(rows, cols, true)

        println("\nМатрица B:")
        B.printMatrix()

        println("\nA + B:")
        (A + B).printMatrix()

        println("\nA - B:")
        (A - B).printMatrix()

        println("\nТранспонированная матрица A:")
        A.transpose().printMatrix()

        if (cols == rows) {

            println("\nA * B:")
            (A * B).printMatrix()

        } else {

            println("\nУмножение A * B невозможно: " +
                    "размерности несовместимы.")
        }


        println("\nКВАДРАТНАЯ МАТРИЦА")

        val size = readPositiveInt(
            "Размер квадратной матрицы: "
        )

        val C = SquareMatrix(size, true)

        println("\nМатрица C:")
        C.printMatrix()

        println("\nОпределитель:")
        println(C.determinant())



        println("\nОбратная матрица:")

        val inverse = C.inverse()

        if (inverse == null) {

            println("Обратной матрицы не существует.")

        } else {

            inverse.printMatrix()


            println("\nПроверка C * C^(-1):")
            (C * inverse).printMatrix()
        }

    } catch (e: IllegalArgumentException) {

        println("Ошибка: ${e.message}")

    } catch (e: Exception) {

        println("Непредвиденная ошибка: ${e.message}")
    }
}
